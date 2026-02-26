public record InstructionTableField(
//        Integer lc,
        String instruction,
        Integer op1,
        OP2 op2
){}

enum TableType {
    C, S
}