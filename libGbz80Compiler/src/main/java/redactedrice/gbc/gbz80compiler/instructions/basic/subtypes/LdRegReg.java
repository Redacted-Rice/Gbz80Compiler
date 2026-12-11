package redactedrice.gbc.gbz80compiler.instructions.basic.subtypes;


import java.io.IOException;

import redactedrice.gbc.framework.QueuedWriter;
import redactedrice.gbc.gbz80compiler.CompilerConstants.Register;
import redactedrice.gbc.gbz80compiler.instructions.basic.Ld;

public class LdRegReg extends Ld {
    Register to;
    Register from;

    public LdRegReg(Register loadTo, Register loadFrom) {
        super(1); // size
        to = loadTo;
        from = loadFrom;
    }

    @Override
    public void writeStaticBytes(QueuedWriter writer) throws IOException {
        writer.append((byte) (0x40 | (to.getValue() << 3) | (from.getValue())));
    }
}
