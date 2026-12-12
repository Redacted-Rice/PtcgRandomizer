package redactedrice.ptcgr.rom;

import java.util.List;

import redactedrice.gbc.framework.addressing.AddressRange;
import redactedrice.gbc.framework.utils.ByteUtils;
import redactedrice.gbc.gbz80compiler.CodeBlock;
import redactedrice.gbc.gbz80compiler.InstructionParser;
import redactedrice.gbc.gbz80compiler.instructions.addressref.BlockBankLoadedAddress;
import redactedrice.gbc.gbz80compiler.instructions.addressref.BlockGlobalAddress;
import redactedrice.gbc.gbz80compiler.instructions.basic.RawBytes;
import redactedrice.gbc.rompacker.Blocks;
import redactedrice.gbc.rompacker.FixedBlock;
import redactedrice.gbc.rompacker.HybridBlock;
import redactedrice.gbc.rompacker.MovableBlock;
import redactedrice.ptcgr.compiler.PtcgInstructionSetParser;
import redactedrice.ptcgr.constants.CharMapConstants;
import redactedrice.ptcgr.constants.PtcgRomConstants;
import redactedrice.ptcgr.constants.romenums.DeckId;
import redactedrice.ptcgr.data.Card;
import redactedrice.ptcgr.data.CardEffect;
import redactedrice.ptcgr.data.Deck;
import redactedrice.ptcgr.data.MonsterCard;
import redactedrice.ptcgr.data.Move;
import redactedrice.ptcgr.data.customcardeffects.CustomCardEffect;

public final class RomBlockAssembler {
    private RomBlockAssembler() {
    }

    public static void assemble(Cards cards, Decks decks, Texts texts, Blocks blocks,
            RomSourceMap sourceMap, InstructionParser parser, PtcgInstructionSetParser ptcgParser) {
        finalizeCardTexts(cards, texts);
        addEffectBlocks(cards, blocks, parser);
        addCardBlocks(cards, blocks, sourceMap);
        finalizeDeckTexts(decks, texts);
        addDeckBlocks(cards, decks, blocks, sourceMap);
        ptcgParser.finalizeAndAddTexts(texts);
        addTextBlocks(texts, blocks, sourceMap);
    }

    private static void finalizeCardTexts(Cards cards, Texts texts) {
        for (Card card : cards.cards().listOrderedByCardId()) {
            card.finalizeAndAddTexts(texts);
        }
    }

    private static void finalizeDeckTexts(Decks decks, Texts texts) {
        for (Deck deck : decks.getDecks()) {
            deck.finalizeAndAddTexts(texts);
        }
    }

    private static void addEffectBlocks(Cards cards, Blocks blocks, InstructionParser parser) {
        boolean needsMultibankTweak = false;
        for (MonsterCard card : cards.cards().monsterCards().listOrderedByCardId()) {
            for (int moveIndex = 0; moveIndex < MonsterCard.MAX_NUM_MOVES; moveIndex++) {
                Move move = card.moveAt(moveIndex);
                CardEffect cardEffect = move.getEffect();
                if (!(cardEffect instanceof CustomCardEffect customEffect)) {
                    continue;
                }

                List<MovableBlock> effectBlocks = customEffect.convertToBlocks();
                for (MovableBlock block : effectBlocks) {
                    blocks.addMovableBlock(block);
                }
                if (customEffect.hasCompiledFunctions()) {
                    needsMultibankTweak = true;
                }
            }
        }
        if (needsMultibankTweak) {
            CustomCardEffect.addTweakToAllowEffectsInMoreBanks(blocks, parser);
        }
    }

    private static void addDeckBlocks(Cards cards, Decks decks, Blocks blocks,
            RomSourceMap sourceMap) {
        CodeBlock deckPtrs = newPointerTable("internal_deckPointers", sourceMap.getDeckPointerTable());
        // No null in this one - its just straight to decks unlike cards

        // Iterate in the same deck order
        for (DeckId deckId : DeckId.values()) {
            Deck deck = decks.getDeck(deckId);
            if (deck.isPlaceholder()) {
                AddressRange origRange = sourceMap.getDeckRange(deck.getDeckId());
                if (origRange == null) {
                    throw new IllegalStateException(
                            "Placeholder deck has no original ROM range: " + deckId);
                }
                int storedPtr = origRange.getStart() - PtcgRomConstants.DECK_POINTER_OFFSET;
                deckPtrs.appendInstruction(new RawBytes(
                        ByteUtils.shortToLittleEndianBytes((short) storedPtr)));
            } else {
                HybridBlock deckBlock = toDeckHybridBlock(deck, cards, sourceMap);
                blocks.addHybridBlock(deckBlock);
                deckPtrs.appendInstruction(
                        new BlockBankLoadedAddress(deckBlock.getMovableBlock().getId(), false));
            }
        }

        deckPtrs.appendInstruction(new RawBytes((byte) 0, (byte) 0));
        blocks.addFixedBlock(new FixedBlock(deckPtrs, PtcgRomConstants.DECK_POINTERS_LOC));
    }

    private static void addCardBlocks(Cards cards, Blocks blocks, RomSourceMap sourceMap) {
        CodeBlock cardPtrs = newPointerTable("internal_cardPointers", sourceMap.getCardPointerTable());
        cardPtrs.appendInstruction(new RawBytes((byte) 0, (byte) 0));

        // Monsters by dexNumber so randomized pokedex order matches the pointer table.
        for (Card card : cards.cards().listCustomSort(Card.ROM_SORTER)) {
            HybridBlock cardBlock = toCardHybridBlock(card, sourceMap);
            blocks.addHybridBlock(cardBlock);
            cardPtrs.appendInstruction(
                    new BlockBankLoadedAddress(cardBlock.getMovableBlock().getId(), false));
        }

        cardPtrs.appendInstruction(new RawBytes((byte) 0, (byte) 0));
        blocks.addFixedBlock(new FixedBlock(cardPtrs, PtcgRomConstants.CARD_POINTERS_LOC));
    }

    private static void addTextBlocks(Texts texts, Blocks blocks, RomSourceMap sourceMap) {
        CodeBlock textPtrs = newPointerTable("internal_textPointers", sourceMap.getTextPointerTable());
        textPtrs.appendInstruction(new RawBytes((byte) 0, (byte) 0, (byte) 0));

        String nullTextLabel = "";
        int usedCount = 1;
        short textId = 1;
        for (; usedCount < texts.count(); textId++) {
            if (!texts.hasTextId(textId)) {
                if (nullTextLabel.isEmpty()) {
                    nullTextLabel = "internal_romTextNull";
                    addTextBlock(texts, textId, nullTextLabel, blocks, sourceMap);
                }

                textPtrs.appendInstruction(new BlockGlobalAddress(nullTextLabel,
                        PtcgRomConstants.TEXT_POINTER_OFFSET));
                continue;
            }

            String textLabel = "internal_romText_" + textId;
            textPtrs.appendInstruction(
                    new BlockGlobalAddress(textLabel, PtcgRomConstants.TEXT_POINTER_OFFSET));
            addTextBlock(texts, textId, textLabel, blocks, sourceMap);
            usedCount++;
        }

        blocks.addFixedBlock(new FixedBlock(textPtrs, PtcgRomConstants.TEXT_POINTERS_LOC));
    }

    private static CodeBlock newPointerTable(String id, AddressRange pointerTableRange) {
        CodeBlock ptrs = new CodeBlock(id);
        if (pointerTableRange != null) {
            ptrs.addByteSourceHint(pointerTableRange);
        }
        return ptrs;
    }

    private static HybridBlock toDeckHybridBlock(Deck deck, Cards cards, RomSourceMap sourceMap) {
        CodeBlock code = deck.convertToCodeBlock(cards.cards());
        AddressRange origRange = sourceMap.getDeckRange(deck.getDeckId());
        if (origRange != null) {
            code.addByteSourceHint(origRange);
            return new HybridBlock(new MovableBlock(code, 0, (byte) 0xC, (byte) 0xD),
                    origRange.getStart());
        }
        return new HybridBlock(new MovableBlock(code, 0, (byte) 0xC, (byte) 0xD), -1);
    }

    private static HybridBlock toCardHybridBlock(Card card, RomSourceMap sourceMap) {
        CodeBlock code = card.convertToCodeBlock();
        AddressRange origRange = sourceMap.getCardRange(card.id);
        if (origRange != null) {
            code.addByteSourceHint(origRange);
            return new HybridBlock(new MovableBlock(code, 0, (byte) 0xC, (byte) 0xD),
                    origRange.getStart());
        }
        return new HybridBlock(new MovableBlock(code, 0, (byte) 0xC, (byte) 0xD), -1);
    }

    private static void addTextBlock(Texts texts, short textId, String textLabel, Blocks blocks,
            RomSourceMap sourceMap) {
        byte[] stringBytes = texts.getAtId(textId).getBytes();

        CodeBlock text = new CodeBlock(textLabel);
        if (stringBytes.length > 0) {
            text.appendInstruction(new RawBytes(stringBytes));
        }
        text.appendInstruction(new RawBytes((byte) CharMapConstants.TEXT_END_CHAR));
        MovableBlock block = new MovableBlock(text, 1, (byte) 0xd, (byte) 0x1c);

        AddressRange origRange = sourceMap.getTextRange(textId);
        if (origRange != null) {
            blocks.addHybridBlock(new HybridBlock(block, origRange.getStart()));
            text.addByteSourceHint(origRange);
        } else {
            blocks.addMovableBlock(block);
        }
    }
}
