package redactedrice.gbc.gbz80compiler;


import java.util.List;

import redactedrice.gbc.gbz80compiler.instructions.Instruction;

public interface InstructionSetParser {
    public Instruction parseInstruction(String instruction, String args, String rootSegment);

    public List<String> getSupportedInstructions();
}
