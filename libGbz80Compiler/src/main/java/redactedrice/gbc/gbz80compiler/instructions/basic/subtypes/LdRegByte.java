package redactedrice.gbc.gbz80compiler.instructions.basic.subtypes;


import java.io.IOException;

import redactedrice.gbc.framework.QueuedWriter;
import redactedrice.gbc.gbz80compiler.CompilerConstants.Register;
import redactedrice.gbc.gbz80compiler.instructions.basic.Ld;

public class LdRegByte extends Ld {
    Register reg;
    byte value;

    public LdRegByte(Register reg, byte value) {
        super(2); // size
        this.reg = reg;
        this.value = value;
    }

    @Override
    public void writeStaticBytes(QueuedWriter writer) throws IOException {
        writer.append((byte) (0x06 | (reg.getValue() << 3)), value);
    }
}
