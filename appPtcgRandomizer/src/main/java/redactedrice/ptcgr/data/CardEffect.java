package redactedrice.ptcgr.data;

import redactedrice.gbc.gbz80compiler.CodeBlock;

public abstract class CardEffect {
    public abstract CardEffect copy();

    public abstract void appendToCodeBlock(CodeBlock block);

    @Override
    public abstract String toString();
}
