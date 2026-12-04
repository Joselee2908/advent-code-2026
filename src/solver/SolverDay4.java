package solver;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class SolverDay4 implements ISolver {

    public void solve() throws IOException {
        List<String> lines = Files.readAllLines(Path.of("resources", "input4.txt"));

        System.out.println("============ Part 1 ============");

        int totalInstructions = 0;

        for (String line : lines) {
            totalInstructions += processLine(line);
        }

        System.out.println("Total instructions: " + totalInstructions);

        System.out.println();
        System.out.println("============ Part 2 ============");

        String part2Input = String.join("", lines);
        System.out.println("Total instructions: " + processLine(part2Input));

    }

    private int processLine(String line) {
        for (int instructionLength = 1; instructionLength <= line.length(); instructionLength++) {
            char[] instruction = new char[instructionLength];
            boolean compatible = true;

            for (int i = 0; i < line.length(); i++) {
                char color = line.charAt(i);
                if (color == '?') {
                    continue;
                }

                int instructionIndex = i % instructionLength;
                if (instruction[instructionIndex] == '\0') {
                    instruction[instructionIndex] = color;
                } else if (instruction[instructionIndex] != color) {
                    compatible = false;
                    break;
                }
            }

            if (compatible) {
                return instructionLength;
            }
        }

        return line.length();
    }
}
