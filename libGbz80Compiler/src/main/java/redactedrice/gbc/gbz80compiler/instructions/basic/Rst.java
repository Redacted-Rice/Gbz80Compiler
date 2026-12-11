package redactedrice.gbc.gbz80compiler.instructions.basic;


import java.io.IOException;
import java.util.Arrays;

import redactedrice.gbc.gbz80compiler.CompilerUtils;
import redactedrice.gbc.gbz80compiler.instructions.BasicInstruction;
import redactedrice.gbc.framework.QueuedWriter;

public class Rst extends BasicInstruction {
    private static final byte MAX_RST_OFFSET = 0x38;

    protected byte rstVal;

    public Rst(byte rstVal) {
        super(1);
        this.rstVal = convertToRstVal(rstVal);
    }

    protected static byte convertToRstVal(byte rst) {
        if (rst < 0) {
            throw new IllegalArgumentException(
                    "rst value must be a multiple of 8 or an index from 0 to 7: " + rst);
        }
        byte val = rst;
        // If its an index instead of the actual value, convert it
        if (val < 8) {
            val *= 8;
        } else if (val % 8 != 0) {
            throw new IllegalArgumentException(
                    "rst value must be a multiple of 8 or an index from 0 to 7: " + rst);
        }
        if (val > MAX_RST_OFFSET) {
            throw new IllegalArgumentException(
                    "rst value must be a multiple of 8 or an index from 0 to 7: " + rst);
        }
        return val;
    }

    public static Rst create(String[] args) {
        final String SUPPORT_STRING = "rst only supports (Byte): Given ";
        if (args.length != 1) {
            throw new IllegalArgumentException(SUPPORT_STRING + Arrays.toString(args));
        }

        return new Rst(CompilerUtils.parseByteArg(args[0]));
    }

    @Override
    public void writeStaticBytes(QueuedWriter writer) throws IOException {
        write(writer, rstVal);
    }

    public static void write(QueuedWriter writer, byte rstValue) throws IOException {
        byte rst = convertToRstVal(rstValue);
        writer.append((byte) (0xC7 | rst));
    }
}
