package redactedrice.gbc.gbz80compiler.instructions.addressref;


import java.io.IOException;

import redactedrice.gbc.gbz80compiler.instructions.AddressRefInstruction;
import redactedrice.gbc.framework.QueuedWriter;
import redactedrice.gbc.framework.SegmentNamingUtils;
import redactedrice.gbc.framework.addressing.AssignedAddresses;
import redactedrice.gbc.framework.addressing.BankAddress;
import redactedrice.gbc.framework.utils.ByteUtils;
import redactedrice.gbc.framework.utils.RomUtils;

public class BlockBankLoadedAddress extends AddressRefInstruction {
    boolean includeBank;
    public static final int SIZE = 2;

    public BlockBankLoadedAddress(String addressLabel, boolean includeBank) {
        super(SegmentNamingUtils.requireFullyQualifiedLabel(addressLabel,
                "BlockBankLoadedAddress"));
        this.includeBank = includeBank;
    }

    public int getSize() {
        return SIZE;
    }

    @Override
    public int getWorstCaseSize(BankAddress unused1, AssignedAddresses unused2,
            AssignedAddresses unused3) {
        return SIZE;
    }

    @Override
    public int writeBytes(QueuedWriter writer, BankAddress unused,
            AssignedAddresses assignedAddresses) throws IOException {
        BankAddress address = assignedAddresses.getThrow(getLabel());
        if (!address.isFullAddress()) {
            throw new IllegalAccessError("BlockBankLoaded Address tried to write address for "
                    + getLabel() + " but it is not fully assigned: " + address.toString());
        }
        write(writer, address);
        return SIZE;
    }

    public static void write(QueuedWriter writer, BankAddress toWrite) throws IOException {
        writer.append(ByteUtils
                .shortToLittleEndianBytes(RomUtils.convertFromBankOffsetToLoadedOffset(toWrite)));
    }
}
