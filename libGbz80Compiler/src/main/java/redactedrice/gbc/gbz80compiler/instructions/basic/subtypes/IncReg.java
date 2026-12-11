package redactedrice.gbc.gbz80compiler.instructions.basic.subtypes;


import java.io.IOException;

import redactedrice.gbc.framework.QueuedWriter;
import redactedrice.gbc.gbz80compiler.CompilerConstants.Register;
import redactedrice.gbc.gbz80compiler.instructions.basic.Inc;

public class IncReg extends Inc {
    Register reg;

    public IncReg(Register reg) {
        super();
        this.reg = reg;
    }

    @Override
    public void writeStaticBytes(QueuedWriter writer) throws IOException {
        writer.append((byte) (0x04 | reg.getValue() << 3));
    }
}
