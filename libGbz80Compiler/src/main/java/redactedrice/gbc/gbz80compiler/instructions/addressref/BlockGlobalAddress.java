package redactedrice.gbc.gbz80compiler.instructions.addressref;


import java.io.IOException;

import redactedrice.gbc.gbz80compiler.instructions.AddressRefInstruction;
import redactedrice.gbc.framework.QueuedWriter;
import redactedrice.gbc.framework.SegmentNamingUtils;
import redactedrice.gbc.framework.addressing.AssignedAddresses;
import redactedrice.gbc.framework.addressing.BankAddress;
import redactedrice.gbc.framework.utils.ByteUtils;
import redactedrice.gbc.framework.utils.RomUtils;

public class BlockGlobalAddress extends AddressRefInstruction {
    public static final int SIZE = 3;
    int offset;

    public BlockGlobalAddress(String addressLabel, int offset) {
        super(SegmentNamingUtils.requireFullyQualifiedLabel(addressLabel, "BlockGlobalAddress"));
        this.offset = offset;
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
        BankAddress address = assignedAddresses.getTry(getLabel());
        if (!address.isFullAddress()) {
            throw new IllegalAccessError("BlockGlobalAddress tried to write address for "
                    + getLabel() + " but it is not fully assigned: " + address.toString());
        }

        write(writer, address, offset);
        return SIZE;
    }

    public static void write(QueuedWriter writer, BankAddress toWrite) throws IOException {
        write(writer, toWrite, 0);
    }

    public static void write(QueuedWriter writer, BankAddress toWrite, int offset)
            throws IOException {
        writer.append(ByteUtils
                .toLittleEndianBytes(RomUtils.convertToGlobalAddress(toWrite) - offset, SIZE));
    }
}
