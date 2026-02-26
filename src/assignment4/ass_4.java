package assignment4;

import assignment3.ass_3;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ass_4 {

    static class MNTEntry {
        int index;
        String macroName;
        int mdtIndex;

        MNTEntry(int index, String macroName, int mdtIndex) {
            this.index = index;
            this.macroName = macroName;
            this.mdtIndex = mdtIndex;
        }
    }

    static List<String> MDT = new ArrayList<>();
    static Map<String, MNTEntry> MNT = new HashMap<>();
    static Map<Integer, String> ALA = new HashMap<>();

    public static void main(String[] args) throws Exception {
        ass_3.main(null);
        loadMDT("src/assignment3/mdt.txt");
        loadMNT("src/assignment3/mnt.txt");

        BufferedReader br = new BufferedReader(
                new FileReader("src/assignment3/intermediate.txt"));

        BufferedWriter bw = new BufferedWriter(
                new FileWriter("src/assignment4/expanded_code.txt"));

        String line;

        while ((line = br.readLine()) != null) {

            if (line.trim().isEmpty())
                continue;

            String[] parts = line.split("\\s+");
            String firstWord = parts[0];

            // Check if macro call
            if (MNT.containsKey(firstWord)) {

                MNTEntry entry = MNT.get(firstWord);
                int mdtPointer = entry.mdtIndex + 1; // skip header

                // Build ALA for actual arguments
                ALA.clear();

                if (parts.length > 1) {
                    String[] actualArgs = parts[1].split(",");
                    for (int i = 0; i < actualArgs.length; i++) {
                        ALA.put(i + 1, actualArgs[i].trim());
                    }
                }

                // Expand macro
                while (!MDT.get(mdtPointer).equals("MEND")) {

                    String macroLine = MDT.get(mdtPointer);

                    for (Integer key : ALA.keySet()) {
                        macroLine = macroLine.replace("#" + key, ALA.get(key));
                    }

                    bw.write(macroLine + "\n");
                    mdtPointer++;
                }
            }
            else {
                // Normal instruction
                bw.write(line + "\n");
            }
        }

        br.close();
        bw.close();

        printExpandedCode("src/assignment4/expanded_code.txt");

        System.out.println("\nPass II of Macroprocessor Completed Successfully.");
    }

    // -------- LOAD MDT --------
    static void loadMDT(String filename) throws Exception {

        BufferedReader br = new BufferedReader(new FileReader(filename));
        String line;

        while ((line = br.readLine()) != null) {
            String[] parts = line.split("\\s+", 2);
            if (parts.length > 1)
                MDT.add(parts[1]);
        }

        br.close();
    }

    // -------- LOAD MNT --------
    static void loadMNT(String filename) throws Exception {

        BufferedReader br = new BufferedReader(new FileReader(filename));
        String line;

        while ((line = br.readLine()) != null) {

            String[] parts = line.trim().split("\\s+");

            if (parts.length >= 3) {
                int index = Integer.parseInt(parts[0]);
                String name = parts[1];
                int mdtIndex = Integer.parseInt(parts[2]);

                MNT.put(name, new MNTEntry(index, name, mdtIndex));
            }
        }

        br.close();
    }

    // -------- PRINT EXPANDED CODE --------
    static void printExpandedCode(String filename) throws Exception {

        BufferedReader br = new BufferedReader(new FileReader(filename));
        String line;

        System.out.println("\n========== EXPANDED ASSEMBLY PROGRAM ==========");
        System.out.println("-----------------------------------------------");

        while ((line = br.readLine()) != null) {
            System.out.println(line);
        }

        br.close();
    }
}