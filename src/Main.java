
//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
void main() {
//    Scanner sc = new Scanner(System.in);
//    System.out.println("input instructions :\n");
    String ins = "START 200\nADD AREG A\nADD BREG B\nEND";

     HashMap<String, String> opcodeTable = new HashMap<>(
            Map.ofEntries(
                    Map.entry("START","AD01"),
                    Map.entry("END","AD02"),
                    Map.entry("ORIGIN","AD03"),
                    Map.entry("EQU","AD04"),
                    Map.entry("ADD","IS01"),
                    Map.entry("MOVER","IS02"),
                    Map.entry("MOVEM","IS03"),
                    Map.entry("SUB","IS04"),
                    Map.entry("STOP","IS05"),
                    Map.entry("MULT","IS06"),
                    Map.entry("DS","DL01"),
                    Map.entry("DC","DL02"),
                    Map.entry("BC","IS07")
            )
    );

    HashMap<String,Integer> registerTable=new HashMap<>(
            Map.ofEntries(
                    Map.entry("AREG",1),
                    Map.entry("BREG",2),
                    Map.entry("CREG",3),
                    Map.entry("DREG",4),
                    Map.entry("ANY",5),
                    Map.entry("LT",6)
            )
    );

    HashMap<String,Integer> conditionTable=new HashMap<>(
            Map.ofEntries(
                    Map.entry("LT",0),
                    Map.entry("LE",1),
                    Map.entry("GT",2),
                    Map.entry("GTE",3),
                    Map.entry("NE",4),
                    Map.entry("ANY",5)
            )
    );

    ArrayList<InstructionTableField> instructionTable = new ArrayList<>();

    HashMap<Integer,SumTableField> sumTable = new HashMap<>();



    StringTokenizer stringTokenizer = new StringTokenizer(ins,"\n");

    while (stringTokenizer.hasMoreTokens()){

        String temp=stringTokenizer.nextToken();
        StringTokenizer instructions = new StringTokenizer(temp," ");

        String instruction=null;
        Integer register=null;
        OP2 operand=null;

        while(instructions.hasMoreTokens()){
            String temp2 =instructions.nextToken();
            if(opcodeTable.containsKey(temp2)){
                instruction=opcodeTable.get(temp2);
            }else if(registerTable.containsKey(temp2)){
                register=registerTable.get(temp2);
            }else if(conditionTable.containsKey(temp2)){
                operand=new OP2(TableType.C, conditionTable.get(temp2));
            }
            else{
                int id=sumTable.size()+1;
                sumTable.put(id,new SumTableField(temp2,2,1 ));
                operand=new OP2(TableType.S, id);
            }

        }
        instructionTable.add(new InstructionTableField(instruction,register,operand));
    }

    for(InstructionTableField instructionTableField:instructionTable){
        System.out.println(instructionTableField);
    }

}
