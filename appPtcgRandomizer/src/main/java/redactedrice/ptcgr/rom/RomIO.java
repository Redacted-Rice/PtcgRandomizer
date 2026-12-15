package redactedrice.ptcgr.rom;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.util.List;

import redactedrice.bpsqueuedwriter.BpsWriter;
import redactedrice.bpsqueuedwriter.compiler.BpsInstructionSetParser;
import redactedrice.gbc.framework.addressing.AssignedAddresses;
import redactedrice.gbc.framework.utils.ByteUtils;
import redactedrice.gbc.gbz80compiler.GbZ80InstructionSetParser;
import redactedrice.gbc.gbz80compiler.InstructionParser;
import redactedrice.gbc.rompacker.Blocks;
import redactedrice.gbc.rompacker.DataManager;
import redactedrice.ptcgr.compiler.PtcgInstructionSetParser;
import redactedrice.ptcgr.constants.PtcgRomConstants;
import redactedrice.ptcgr.data.TrainerMonsterProxyFactory;
import redactedrice.ptcgr.data.customcardeffects.HardcodedEffects;
import redactedrice.ptcgr.rules.Rules;

public class RomIO {
    private RomIO() {
    }

    public static RomData readFromFile(File romFile, Rules rules) throws IOException {
        byte[] rawBytes = Files.readAllBytes(romFile.toPath());
        RomIO.verifyRom(rawBytes);

        RomSourceMap sourceMap = new RomSourceMap();
        Blocks romBlanks = new Blocks();
        Texts texts = RomReader.readTextsFromData(rawBytes, romBlanks, sourceMap);
        Cards cards = RomReader.readCardsFromData(rawBytes, romBlanks, sourceMap, texts);
        Decks decks = RomReader.readDecksFromData(rawBytes, romBlanks, sourceMap, texts);
        TrainerMonsterProxyFactory.attachProxies(cards);

        return new RomData(rawBytes, cards, decks, texts, sourceMap, romBlanks, rules);
    }

    public static void verifyRom(byte[] rawBytes) {
        int expectedSize = PtcgRomConstants.NUMBER_OF_BANKS * PtcgRomConstants.BANK_SIZE;
        if (rawBytes.length != expectedSize) {
            throw new IllegalArgumentException("Failed to verify the rom: Expected size "
                    + expectedSize + " but found " + rawBytes.length);
        }

        int index = PtcgRomConstants.HEADER_LOCATION;
        for (byte headerByte : PtcgRomConstants.HEADER) {
            if (headerByte != rawBytes[index++]) {
                throw new IllegalArgumentException(
                        "Failed to verify the rom: Header is incorrect!");
            }
        }

        verifyGbHeaderChecksum(rawBytes);
    }

    // The standard GB approach for the header checksum. This is not the whole rom
    // but
    // just the header stuff.
    public static void verifyGbHeaderChecksum(byte[] rawBytes) {
        int checksum = 0;
        for (int i = 0x134; i <= 0x14C; i++) {
            checksum = (checksum - ByteUtils.unsignedByteAsShort(rawBytes[i]) - 1) & 0xFF;
        }
        if (checksum != ByteUtils.unsignedByteAsShort(rawBytes[0x14D])) {
            throw new IllegalArgumentException(
                    "Failed to verify the rom: GB header checksum is incorrect!");
        }
    }

    // !!! For BPS Writing Testing only !!!
    static void writeRaw(byte[] rawBytes, File romFile) {
        try (FileOutputStream fos = new FileOutputStream(romFile)) {
            fos.write(rawBytes);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void writePatch(RomData romData, File patchFile) {
        HardcodedEffects.reset();

        PtcgInstructionSetParser ptcgParser = new PtcgInstructionSetParser();
        InstructionParser parser = new InstructionParser(List.of(ptcgParser,
                new BpsInstructionSetParser(), new GbZ80InstructionSetParser()));

        // Copy blocks and texts as we modify these as part of assembling
        Blocks writeBlocks = romData.baselineRomBlanks.copy();
        Texts writeTexts = romData.baselineTexts.copy();
        RomBlockAssembler.assemble(romData.modified.cards, romData.modified.decks, writeTexts,
                writeBlocks, romData.baselineSourceMap, parser, ptcgParser);

        DataManager manager = new DataManager();
        AssignedAddresses assignedAddresses = manager.allocateBlocks(romData.baselineRawBytes, writeBlocks);

        RomIO.writeBpsPatch(patchFile, romData.baselineRawBytes, writeBlocks, assignedAddresses);
    }

    public static void writeBpsPatch(File patchFile, byte[] rawBytes, Blocks blocks,
            AssignedAddresses assignedAddresses) {
        BpsWriter writer = new BpsWriter(rawBytes);
        try {
            blocks.writeBlocks(writer, assignedAddresses);
            writer.writeBps(patchFile, blocks.getAllBlankedBlocks());
        } catch (IOException e) {
            throw new IllegalStateException("Failed to write BPS patch to " + patchFile.getPath(),
                    e);
        }
    }
}
