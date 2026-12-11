package redactedrice.gbc.gbz80compiler.instructions.basic.subtypes;


import java.io.IOException;

import redactedrice.gbc.framework.QueuedWriter;
import redactedrice.gbc.gbz80compiler.CompilerConstants.RegisterPair;
import redactedrice.gbc.gbz80compiler.instructions.basic.Ld;
import redactedrice.gbc.framework.utils.ByteUtils;

public class LdPairShort extends Ld {
    RegisterPair pair;
    short value;

    public LdPairShort(RegisterPair pair, short value) {
        super(3); // size
        this.pair = pair;
        this.value = value;
    }

    @Override
    public void writeStaticBytes(QueuedWriter writer) throws IOException {
        writer.append((byte) (0x01 | (pair.getValue() << 4)));
        writer.append(ByteUtils.shortToLittleEndianBytes(value));
    }
}
