package assignment1;

import java.io.*;
import java.util.*;

public class ass_1 {

    static class Symbol {
        String name;
        int address;

        Symbol(String name, int address) {
            this.name = name;
            this.address = address;
        }
    }

    static class Literal {
        String literal;
        int address;

        Literal(String literal) {
            this.literal = literal;
            this.address = -1;
        }
    }

    static Map<String, String> OPTAB = new HashMap<>();
    static Map<String, Integer> REGTAB = new HashMap<>();
    static Map<String, Symbol> SYMTAB = new LinkedHashMap<>();
    static List<Literal> LITTAB = new ArrayList<>();
    static List<Integer> POOLTAB = new ArrayList<>();

    static int LC = 0;

    public static void main(String[] args) throws Exception {
        System.out.println("Executing Pass 1...");

        initializeTables();

        BufferedReader br = new BufferedReader(
                new FileReader("src/assignment1/input.asm"));

        BufferedWriter icWriter = new BufferedWriter(
                new FileWriter("src/assignment1/intermediate.txt"));

        BufferedWriter poolTabWriter = new BufferedWriter(
                new FileWriter("src/assignment1/pool_table.txt"));

        BufferedWriter litTabWriter = new BufferedWriter(
                new FileWriter("src/assignment1/literal_tab.txt"));

        BufferedWriter symTabWriter = new BufferedWriter(
                new FileWriter("src/assignment1/symbol_tab.txt"));

        String line;
        POOLTAB.add(0); // first pool

        while ((line = br.readLine()) != null) {

            if (line.trim().isEmpty())
                continue;

            String[] tokens = line.trim().split("\\s+");

            int index = 0;
            String label = null;

            // -------- LABEL HANDLING --------
            if (!OPTAB.containsKey(tokens[0]) &&
                    !tokens[0].equals("DC") &&
                    !tokens[0].equals("DS")) {

                label = tokens[0];

                if (!SYMTAB.containsKey(label)) {
                    SYMTAB.put(label, new Symbol(label, LC));
                }

                index++;
            }

            String opcode = tokens[index];

            // -------- START --------
            if (opcode.equals("START")) {
                LC = Integer.parseInt(tokens[index + 1]);
                icWriter.write("(AD,01) (C," + LC + ")\n");
            }

            // -------- END --------
            else if (opcode.equals("END")) {
                processLiterals(icWriter);
                icWriter.write("(AD,02)\n");
            }

            // -------- ORIGIN --------
            else if (opcode.equals("ORIGIN")) {
                LC = evaluateExpression(tokens[index + 1]);
                icWriter.write("(AD,03) (C," + LC + ")\n");
            }

            // -------- EQU --------
            else if (opcode.equals("EQU")) {
                int value = evaluateExpression(tokens[index + 1]);
                if (label != null)
                    SYMTAB.get(label).address = value;

                icWriter.write("(AD,04)\n");
            }

            // -------- LTORG --------
            else if (opcode.equals("LTORG")) {
                processLiterals(icWriter);
                icWriter.write("(AD,05)\n");
            }

            // -------- DC --------
            else if (opcode.equals("DC")) {

                if (label != null)
                    SYMTAB.get(label).address = LC;

                icWriter.write("(DL,01) (C," + tokens[index + 1] + ")\n");
                LC++;
            }

            // -------- DS --------
            else if (opcode.equals("DS")) {

                if (label != null)
                    SYMTAB.get(label).address = LC;

                icWriter.write("(DL,02) (C," + tokens[index + 1] + ")\n");
                LC += Integer.parseInt(tokens[index + 1]);
            }

            // -------- IMPERATIVE STATEMENTS --------
            else if (OPTAB.containsKey(opcode)) {

                icWriter.write("(IS," + OPTAB.get(opcode) + ") ");

                for (int i = index + 1; i < tokens.length; i++) {

                    if (REGTAB.containsKey(tokens[i])) {
                        icWriter.write("(R," + REGTAB.get(tokens[i]) + ") ");
                    }

                    else if (tokens[i].startsWith("=")) {

                        // Avoid duplicate literals
                        int litIndex = getLiteralIndex(tokens[i]);
                        icWriter.write("(L," + litIndex + ") ");
                    }

                    else {

                        if (!SYMTAB.containsKey(tokens[i])) {
                            SYMTAB.put(tokens[i], new Symbol(tokens[i], -1));
                        }

                        int symIndex = new ArrayList<>(SYMTAB.keySet()).indexOf(tokens[i]);
                        icWriter.write("(S," + symIndex + ") ");
                    }
                }

                icWriter.write("\n");
                LC++;
            }
        }

        saveAndPrintTables(symTabWriter, litTabWriter, poolTabWriter);

        br.close();
        icWriter.close();
        symTabWriter.close();
        litTabWriter.close();
        poolTabWriter.close();

        System.out.println("\nPass 1 Completed Successfully.");
    }

    // -------- INITIALIZE TABLES --------
    static void initializeTables() {

        OPTAB.put("STOP", "00");
        OPTAB.put("ADD", "01");
        OPTAB.put("SUB", "02");
        OPTAB.put("MULT", "03");
        OPTAB.put("MOVER", "04");
        OPTAB.put("MOVEM", "05");
        OPTAB.put("COMP", "06");
        OPTAB.put("BC", "07");
        OPTAB.put("DIV", "08");
        OPTAB.put("READ", "09");
        OPTAB.put("PRINT", "10");

        OPTAB.put("START", "AD");
        OPTAB.put("END", "AD");
        OPTAB.put("ORIGIN", "AD");
        OPTAB.put("EQU", "AD");
        OPTAB.put("LTORG", "AD");

        REGTAB.put("AREG", 1);
        REGTAB.put("BREG", 2);
        REGTAB.put("CREG", 3);
        REGTAB.put("DREG", 4);
    }

    // -------- PROCESS LITERALS --------
    static void processLiterals(BufferedWriter writer) throws IOException {
        for (Literal lit : LITTAB) {
            if (lit.address == -1) {
                lit.address = LC;
                writer.write("(DL,01) (C," + lit.literal.substring(2, lit.literal.length() - 1) + ")\n");
                LC++;
            }
        }
        POOLTAB.add(LITTAB.size());
    }

    // -------- GET LITERAL INDEX --------
    static int getLiteralIndex(String literal) {
        for (int i = 0; i < LITTAB.size(); i++) {
            if (LITTAB.get(i).literal.equals(literal))
                return i;
        }
        LITTAB.add(new Literal(literal));
        return LITTAB.size() - 1;
    }

    // -------- EXPRESSION EVALUATION --------
    static int evaluateExpression(String expr) {

        if (expr.contains("+")) {
            String[] parts = expr.split("\\+");
            return SYMTAB.get(parts[0]).address + Integer.parseInt(parts[1]);
        }

        if (expr.contains("-")) {
            String[] parts = expr.split("-");
            return SYMTAB.get(parts[0]).address - Integer.parseInt(parts[1]);
        }

        if (SYMTAB.containsKey(expr))
            return SYMTAB.get(expr).address;

        return Integer.parseInt(expr);
    }

    // -------- SAVE + PRINT TABLES --------
    static void saveAndPrintTables(BufferedWriter symWriter,
                                   BufferedWriter litWriter,
                                   BufferedWriter poolWriter) throws IOException {

        System.out.println("\nSYMBOL TABLE:");
        int i = 0;
        for (Symbol s : SYMTAB.values()) {
            System.out.println(i + "  " + s.name + "  " + s.address);
            symWriter.write(i + " " + s.name + " " + s.address + "\n");
            i++;
        }

        System.out.println("\nLITERAL TABLE:");
        for (int j = 0; j < LITTAB.size(); j++) {
            System.out.println(j + "  " + LITTAB.get(j).literal + "  " + LITTAB.get(j).address);
            litWriter.write(j + " " + LITTAB.get(j).literal + " " + LITTAB.get(j).address + "\n");
        }

        System.out.println("\nPOOL TABLE:");
        for (int k = 0; k < POOLTAB.size(); k++) {
            System.out.println(k + "  " + POOLTAB.get(k));
            poolWriter.write(k + " " + POOLTAB.get(k) + "\n");
        }
    }
}