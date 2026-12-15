package redactedrice.ptcgr.compiler;

import java.io.IOException;
import java.util.Arrays;

import redactedrice.gbc.framework.QueuedWriter;
import redactedrice.gbc.framework.SegmentNamingUtils;
import redactedrice.gbc.framework.addressing.AssignedAddresses;
import redactedrice.gbc.framework.addressing.BankAddress;
import redactedrice.gbc.gbz80compiler.CompilerConstants.InstructionConditions;
import redactedrice.gbc.gbz80compiler.CompilerUtils;
import redactedrice.gbc.gbz80compiler.instructions.Instruction;
import redactedrice.gbc.gbz80compiler.instructions.addressref.BlockGlobalAddress;
import redactedrice.gbc.gbz80compiler.instructions.addressref.Call;
import redactedrice.gbc.gbz80compiler.instructions.addressref.Jr;
import redactedrice.gbc.gbz80compiler.instructions.basic.Rst;

public class FarCall extends Call {
    protected BankAddress toGoTo;

    protected FarCall(String labelToGoTo, InstructionConditions conditions) {
        super(labelToGoTo, conditions);
        toGoTo = BankAddress.UNASSIGNED;
    }

    protected FarCall(int addressToGoTo, InstructionConditions conditions) {
        super((short) -1, conditions);
        toGoTo = new BankAddress(addressToGoTo);
    }

    public static FarCall create(String[] args, String rootSegment) {
        final String supportedArgs = "call/farcall only supports (int gloabalAddressToGoTo), (String labelToGoTo), (InstructionCondition, int gloabalAddressToGoTo) and (InstructionCondition, String labelToGoTo): ";

        String labelOrAddrToGoTo = args[0];
        InstructionConditions conditions = InstructionConditions.NONE;
        if (args.length == 2) {
            labelOrAddrToGoTo = args[1];
            try {
                conditions = CompilerUtils.parseInstructionConditionsArg(args[0]);
            } catch (IllegalArgumentException iae) {
                throw new IllegalArgumentException(supportedArgs + iae.getMessage());
            }
        } else if (args.length != 1) {
            throw new IllegalArgumentException(supportedArgs + "given " + Arrays.toString(args));
        }

        // See if its a hex address
        try {
            return new FarCall(CompilerUtils.parseGlobalAddrArg(labelOrAddrToGoTo), conditions);
        }
        // Otherwise it should be a label
        catch (IllegalArgumentException iae) {
            if (SegmentNamingUtils.isOnlySubsegmentPartOfLabel(labelOrAddrToGoTo)) {
                labelOrAddrToGoTo = CompilerUtils.formSegmentLabelArg(labelOrAddrToGoTo,
                        rootSegment);
            }
            return new FarCall(labelOrAddrToGoTo, conditions);
        }
    }

    protected BankAddress getAddressToGoTo(AssignedAddresses assignedAddresses,
            AssignedAddresses tempAssigns) {
        BankAddress found = toGoTo;
        if (!found.isFullAddress()) {
            found = Instruction.tryGetAddress(getLabel(), assignedAddresses, tempAssigns);
        }
        return found;
    }

    @Override
    public int getWorstCaseSize(BankAddress instructAddress, AssignedAddresses assignedAddresses,
            AssignedAddresses tempAssigns) {
        BankAddress found = getAddressToGoTo(assignedAddresses, tempAssigns);
        // If its not assigned, assume the worst
        if (!instructAddress.isFullAddress() || !found.isFullAddress()
                || isFarJpCall(instructAddress, found)) {
            return getFarJpCallSize();
        }

        // "normal" call
        return super.getWorstCaseSize(instructAddress, assignedAddresses, tempAssigns);
    }

    protected static boolean isFarJpCall(BankAddress instructAddress, BankAddress toGoTo) {
        return !isValidCall(instructAddress, toGoTo);
    }

    private static final int UNCONDITIONAL_FAR_JP_CALL_SIZE = 4;
    private static final int JR_INSTRUCT_SIZE = 2;

    protected int getFarJpCallSize() {
        // To do a conditional farcall we need to do a JR before it
        if (getConditions() != InstructionConditions.NONE) {
            return UNCONDITIONAL_FAR_JP_CALL_SIZE + JR_INSTRUCT_SIZE;
        }
        return UNCONDITIONAL_FAR_JP_CALL_SIZE;
    }

    private static int getUnconditionalFarJpCallSize() {
        return UNCONDITIONAL_FAR_JP_CALL_SIZE;
    }

    @Override
    public int writeBytes(QueuedWriter writer, BankAddress instructionAddress,
            AssignedAddresses assignedAddresses) throws IOException {
        BankAddress foundAddress = getAddressToGoTo(assignedAddresses, null);
        if (!foundAddress.isFullAddress()) {
            if (getLabel() != null) {
                throw new IllegalAccessError("FarCall tried to write address for " + getLabel()
                        + " but it is not fully assigned");
            }
            throw new IllegalAccessError(
                    "FarCall tried to write specific address but it is not fully assigned");
        }

        if (isFarJpCall(instructionAddress, foundAddress)) {
            int writeSize = 0;
            // To do a conditional far jp/call we need to do a JR before it
            if (getConditions() != InstructionConditions.NONE) {
                // Write a local JR to skip the far call
                writeSize += Jr.write(writer, getConditions().negate(), (byte) getUnconditionalFarJpCallSize());
            }

            writeSize += writeFarJpCall(writer, foundAddress);
            return writeSize;
        } else // normal call
        {
            return super.writeBytes(writer, instructionAddress, assignedAddresses);
        }
    }

    protected int writeFarJpCall(QueuedWriter writer, BankAddress addressToCall)
            throws IOException {
        // This is an "RST" call (id 0xC7). These are special calls loaded into the ROM at the
        // beginning. For
        // this ROM, RST5 (id 0x28) jumps to the "FarCall" function in the home.asm which handles
        // doing the call to any location in the ROM
        Rst.write(writer, (byte) 0x28);

        // Write the address after the rst. This is how this specific call works
        BlockGlobalAddress.write(writer, addressToCall);
        return UNCONDITIONAL_FAR_JP_CALL_SIZE;
    }
}
