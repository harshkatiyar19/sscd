package assignment2;
import assignment1.ass_1;

import java.io.*;
import java.util.*;

class ass_2 {

    static class Symbol {
        int index;
        String name;
        int address;

        Symbol(int index, String name, int address) {
            this.index = index;
            this.name = name;
            this.address = address;
        }
    }

    static class Literal {
        int index;
        String literal;
        int address;

        Literal(int index, String literal, int address) {
            this.index = index;
            this.literal = literal;
            this.address = address;
        }
    }

    static Map<Integer, Symbol> SYMTAB = new HashMap<>();
    static Map<Integer, Literal> LITTAB = new HashMap<>();

    public static void main(String[] args) throws Exception {

//        ass_4.main(null);
        ass_1.main(null);

        System.out.println("Now executing Pass 2...");

        loadSymbolTable("src/assignment1/symbol_tab.txt");
        loadLiteralTable("src/assignment1/literal_tab.txt");

        BufferedReader br = new BufferedReader(
                new FileReader("src/assignment1/intermediate.txt"));

        BufferedWriter bw = new BufferedWriter(
                new FileWriter("src/assignment2/machineCode.txt"));

        String line;
        int LC = 0;

        while ((line = br.readLine()) != null) {

            if (line.trim().isEmpty())
                continue;

            // Ignore Assembler Directives
            if (line.contains("(AD"))
                continue;

            // ---------------- DL : DC ----------------
            if (line.contains("(DL,01)")) {

                int value = extractConstant(line);

                bw.write(String.format("%03d 00 0 %03d\n", LC, value));
                LC++;
                continue;
            }

            // ---------------- DL : DS ----------------
            if (line.contains("(DL,02)")) {

                int size = extractConstant(line);
                LC += size;
                continue;
            }

            // ---------------- IS ----------------
            if (line.contains("(IS")) {

                int opcode = extractOpcode(line);
                int reg = extractRegister(line);
                int memAddr = extractMemoryAddress(line);

                bw.write(String.format("%03d %02d %01d %03d\n",
                        LC, opcode, reg, memAddr));

                LC++;
            }
        }

        br.close();
        bw.close();

        System.out.println("Pass 2 Completed Successfully.");

        printMachineCode("src/assignment2/machineCode.txt");
    }

    // ---------------- SAFE EXTRACT METHODS ----------------

    static int extractConstant(String line) {

        int start = line.indexOf("(C,") + 3;
        int end = line.indexOf(")", start);
        return Integer.parseInt(line.substring(start, end));
    }

    static int extractOpcode(String line) {

        int start = line.indexOf("(IS,") + 4;
        int end = line.indexOf(")", start);
        return Integer.parseInt(line.substring(start, end));
    }

    static int extractRegister(String line) {

        if (!line.contains("(R,"))
            return 0;

        int start = line.indexOf("(R,") + 3;
        int end = line.indexOf(")", start);
        return Integer.parseInt(line.substring(start, end));
    }

    static int extractMemoryAddress(String line) {

        if (line.contains("(S,")) {
            int start = line.indexOf("(S,") + 3;
            int end = line.indexOf(")", start);
            int index = Integer.parseInt(line.substring(start, end));
            return SYMTAB.get(index).address;
        }

        if (line.contains("(L,")) {
            int start = line.indexOf("(L,") + 3;
            int end = line.indexOf(")", start);
            int index = Integer.parseInt(line.substring(start, end));
            return LITTAB.get(index).address;
        }

        if (line.contains("(C,")) {
            return extractConstant(line);
        }

        return 0;
    }

    // ---------------- TABLE LOADERS ----------------

    static void loadSymbolTable(String filename) throws Exception {

        BufferedReader br = new BufferedReader(new FileReader(filename));
        String line;

        while ((line = br.readLine()) != null) {

            if (line.trim().isEmpty())
                continue;

            String[] parts = line.trim().split("\\s+");

            if (parts.length < 3)
                continue;

            int index = Integer.parseInt(parts[0]);
            String name = parts[1];
            int address = Integer.parseInt(parts[2]);

            SYMTAB.put(index, new Symbol(index, name, address));
        }

        br.close();
    }

    static void loadLiteralTable(String filename) throws Exception {

        BufferedReader br = new BufferedReader(new FileReader(filename));
        String line;

        while ((line = br.readLine()) != null) {

            if (line.trim().isEmpty())
                continue;

            String[] parts = line.trim().split("\\s+");

            if (parts.length < 3)
                continue;

            int index = Integer.parseInt(parts[0]);
            String literal = parts[1];
            int address = Integer.parseInt(parts[2]);

            LITTAB.put(index, new Literal(index, literal, address));
        }

        br.close();
    }
    // ---------------- PRINT MACHINE CODE ----------------
    static void printMachineCode(String filename) throws IOException {

        BufferedReader br = new BufferedReader(new FileReader(filename));
        String line;

        System.out.println("\n======= GENERATED MACHINE CODE =======");
        System.out.println("LC     OPCODE   REG   MEMORY");
        System.out.println("--------------------------------------");

        while ((line = br.readLine()) != null) {

            if (line.trim().isEmpty())
                continue;

            String[] parts = line.trim().split("\\s+");

            if (parts.length >= 4) {
                System.out.printf("%-6s %-8s %-5s %-6s\n",
                        parts[0], parts[1], parts[2], parts[3]);
            }
        }

        br.close();
    }
}