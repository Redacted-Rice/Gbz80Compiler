package redactedrice.gbc.gbz80compiler.instructions.addressref;


import java.io.IOException;

import redactedrice.gbc.gbz80compiler.CompilerConstants.InstructionConditions;
import redactedrice.gbc.gbz80compiler.instructions.Instruction;
import redactedrice.gbc.gbz80compiler.instructions.AddressRefInstruction;
import redactedrice.gbc.framework.QueuedWriter;
import redactedrice.gbc.framework.addressing.AssignedAddresses;
import redactedrice.gbc.framework.addressing.BankAddress;
import redactedrice.gbc.framework.utils.ByteUtils;
import redactedrice.gbc.framework.utils.RomUtils;

public class JumpCommon extends AddressRefInstruction {
    protected InstructionConditions conditions;
    protected short addressToGoTo;
    // TODO: Have optimization settings to prevent JR & JP conversion?
    protected boolean isJr;

    protected JumpCommon(String labelToGoTo, InstructionConditions conditions, boolean isJr) {
        super(labelToGoTo);
        this.conditions = conditions;
        addressToGoTo = -1;
        this.isJr = isJr;
    }

    // Only allowed for JP
    protected JumpCommon(short bankLoadedAddressToGoTo, InstructionConditions conditions,
            boolean isJr) {
        this.conditions = conditions;
        this.addressToGoTo = bankLoadedAddressToGoTo;
        this.isJr = isJr;
    }

    protected static boolean canJr(BankAddress instAddress, BankAddress addressToGoTo) {
        // If we don't have full addresses we can't tell if we can jump or not
        if (!instAddress.isFullAddress() || !addressToGoTo.isFullAddress()) {
            return false;
        }

        return isValidJrDistance(getJrValue(instAddress, addressToGoTo));
    }

    protected static boolean canJr(int instAddress, int addressToGoTo) {
        return isValidJrDistance(getJrValue(instAddress, addressToGoTo));
    }

    protected static int getJrValue(BankAddress instAddress, BankAddress addressToGoTo) {
        if (!instAddress.isSameBank(addressToGoTo)) {
            return Integer.MAX_VALUE;
        }
        return getJrValue(addressToGoTo.getAddressInBank(), instAddress.getAddressInBank());
    }

    protected static int getJrValue(int instBankLoadedAddress, int bankLoadedAddressToGoTo) {
        // Minus 2 because its relative to the end of the jump
        // instruction (i.e. we jump less far) and we assume JR for this
        return instBankLoadedAddress - bankLoadedAddressToGoTo - 2;
    }

    protected static boolean isValidJump(BankAddress instructAddr, BankAddress labelAddr) {
        // It must be either in the same bank or in the always loaded bank
        return labelAddr.getBank() == instructAddr.getBank() || labelAddr.getBank() == 0
                || instructAddr.getBank() == 0;
    }

    protected static boolean isValidJrDistance(int distance) {
        return distance >= -128 && distance <= 127;
    }

    @Override
    public int getWorstCaseSize(BankAddress instructAddress, AssignedAddresses assignedAddresses,
            AssignedAddresses tempAssigns) {
        BankAddress toGoTo = Instruction.tryGetAddress(getLabel(), assignedAddresses, tempAssigns);
        if (canJr(instructAddress, toGoTo)) {
            return 2;
        }
        return 3;
    }

    @Override
    public int writeBytes(QueuedWriter writer, BankAddress instructionAddress,
            AssignedAddresses assignedAddresses) throws IOException {
        short localAddr = addressToGoTo;
        if (addressToGoTo < 0) {
            BankAddress labelAddr = Instruction.tryGetAddress(getLabel(), assignedAddresses, null);
            if (!isValidJump(instructionAddress, labelAddr)) {
                throw new IllegalArgumentException("Assigned address for jump at "
                        + instructionAddress.toString()
                        + " is not in range of assigned label address at " + labelAddr.toString());
            }
            localAddr = RomUtils.convertFromBankOffsetToLoadedOffset(labelAddr);
        }
        short instLocalAddr = RomUtils.convertFromBankOffsetToLoadedOffset(instructionAddress);

        // JR
        if (canJr(instLocalAddr, localAddr)) {
            return Jr.write(writer, conditions, (byte) getJrValue(instLocalAddr, localAddr));
        }

        // JP
        // Unconditional jump
        if (InstructionConditions.NONE == conditions) {
            writer.append((byte) 0xC3);
        } else // conditional jump
        {
            writer.append((byte) ((byte) 0xC2 | ((conditions.getValue() << 3) & 0xff)));
        }

        // Now write the local address
        writer.append(ByteUtils.shortToLittleEndianBytes(localAddr));
        return 3;
    }
}
