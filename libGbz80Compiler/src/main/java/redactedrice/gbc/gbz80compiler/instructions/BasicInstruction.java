package redactedrice.gbc.gbz80compiler.instructions;


import java.io.IOException;
import java.util.Map;

import redactedrice.gbc.framework.QueuedWriter;
import redactedrice.gbc.framework.addressing.AssignedAddresses;
import redactedrice.gbc.framework.addressing.BankAddress;

public abstract class BasicInstruction extends FixedLengthInstruction {
    protected BasicInstruction(int size) {
        super(size);
    }

    @Override
    public boolean containsOnlySubsegmentPartOfLabel() {
        return false;
    }

    @Override
    public void replacePlaceholderIfPresent(Map<String, String> placeholderToArgs) {
        // Nothing to do!
    }

    @Override
    public void writeFixedSizeBytes(QueuedWriter writer, BankAddress unused1,
            AssignedAddresses unused2) throws IOException {
        writeStaticBytes(writer);
    }

    public abstract void writeStaticBytes(QueuedWriter writer) throws IOException;
}
