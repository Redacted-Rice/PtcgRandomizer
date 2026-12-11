package redactedrice.ptcgr.data.customcardeffects;

import redactedrice.gbc.framework.addressing.BankAddress;
import redactedrice.gbc.rompacker.MovableBlock;

public class EffectFunction {
    private MovableBlock block;
    private short address;

    EffectFunction(MovableBlock block) {
        this.block = block;
        this.address = BankAddress.UNASSIGNED_ADDRESS;
    }

    EffectFunction(short address) {
        this.block = null;
        this.address = address;
    }

    public boolean isExistingFunction() {
        return block == null;
    }

    public MovableBlock getBlock() {
        return block;
    }

    public short getAddress() {
        return address;
    }

    EffectFunction copy() {
        if (isExistingFunction()) {
            return new EffectFunction(address);
        }
        return new EffectFunction(block);
    }
}
