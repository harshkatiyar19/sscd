package assignment3;

import java.io.*;
import java.util.*;

public class ass_3 {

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
    static List<MNTEntry> MNT = new ArrayList<>();
    static Map<String, Integer> ALA = new LinkedHashMap<>();

    public static void main(String[] args) throws Exception {

        BufferedReader br = new BufferedReader(
                new FileReader("src/assignment3/input.asm"));

        BufferedWriter intermediateWriter = new BufferedWriter(
                new FileWriter("src/assignment3/intermediate.txt"));

        BufferedWriter mdtWriter = new BufferedWriter(
                new FileWriter("src/assignment3/mdt.txt"));

        BufferedWriter mntWriter = new BufferedWriter(
                new FileWriter("src/assignment3/mnt.txt"));

        BufferedWriter alaWriter = new BufferedWriter(
                new FileWriter("src/assignment3/ala.txt"));

        String line;
        int mdtIndex = 0;
        int mntIndex = 0;
        boolean insideMacro = false;

        while ((line = br.readLine()) != null) {

            if (line.trim().equals("MACRO")) {
                insideMacro = true;

                // Next line contains macro header
                String header = br.readLine();
                String[] parts = header.split("\\s+");

                String macroName = parts[0];
                String[] ar = parts[1].split(",");

                // Add to MNT
                MNT.add(new MNTEntry(mntIndex++, macroName, mdtIndex));

                // Fill ALA
                int alaIndex = 1;
                for (String arg : ar) {
                    ALA.put(arg.trim(), alaIndex++);
                }

                // Add header to MDT with positional parameters
                String replacedHeader = macroName;
                for (String arg : ar) {
                    replacedHeader += " #" + ALA.get(arg.trim());
                }

                MDT.add(replacedHeader);
                mdtIndex++;

                continue;
            }

            if (insideMacro) {

                if (line.trim().equals("MEND")) {
                    MDT.add("MEND");
                    mdtIndex++;
                    insideMacro = false;
                    continue;
                }

                // Replace parameters with positional notation
                for (String key : ALA.keySet()) {
                    line = line.replace(key, "#" + ALA.get(key));
                }

                MDT.add(line);
                mdtIndex++;
            }
            else {
                // Write non-macro lines to intermediate file
                intermediateWriter.write(line + "\n");
            }
        }

        // -------- WRITE MDT --------
        for (int i = 0; i < MDT.size(); i++) {
            mdtWriter.write(i + " " + MDT.get(i) + "\n");
        }

        // -------- WRITE MNT --------
        for (MNTEntry entry : MNT) {
            mntWriter.write(entry.index + " " + entry.macroName +
                    " " + entry.mdtIndex + "\n");
        }

        // -------- WRITE ALA --------
        int index = 1;
        for (String key : ALA.keySet()) {
            alaWriter.write(index++ + " " + key + "\n");
        }

        br.close();
        intermediateWriter.close();
        mdtWriter.close();
        mntWriter.close();
        alaWriter.close();

        System.out.println("Pass 1 of Macroprocessor Completed Successfully.");
        printMDT();
        printMNT();
        printALA();
    }
    // -------- PRINT MDT --------
    static void printMDT() {

        System.out.println("\n========== MACRO DEFINITION TABLE (MDT) ==========");
        System.out.println("Index\tInstruction");
        System.out.println("-----------------------------------------------");

        for (int i = 0; i < MDT.size(); i++) {
            System.out.println(i + "\t" + MDT.get(i));
        }
    }
    // -------- PRINT MNT --------
    static void printMNT() {

        System.out.println("\n========== MACRO NAME TABLE (MNT) ==========");
        System.out.println("Index\tMacro Name\tMDT Index");
        System.out.println("-----------------------------------------------");

        for (MNTEntry entry : MNT) {
            System.out.println(entry.index + "\t" +
                    entry.macroName + "\t\t" +
                    entry.mdtIndex);
        }
    }
    // -------- PRINT ALA --------
    static void printALA() {

        System.out.println("\n========== ARGUMENT LIST ARRAY (ALA) ==========");
        System.out.println("Index\tDummy Argument");
        System.out.println("-----------------------------------------------");

        int index = 1;
        for (String key : ALA.keySet()) {
            System.out.println(index++ + "\t" + key);
        }
    }
}