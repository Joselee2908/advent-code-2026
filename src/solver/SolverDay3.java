package solver;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class SolverDay3 implements ISolver {

    private int height;
    private int width;
    private char[][] matrix;

    public void solve() throws IOException {
        List<String> lines = Files.readAllLines(Path.of("resources", "input3.txt"));
        matrix = lines.stream()
            .map(String::toCharArray)
            .toArray(char[][]::new);

        height = matrix.length;
        width = matrix[0].length;

        System.out.println("============ Part 1 ============");

        int squareCount = 0;

        for (int i = 0; i < matrix.length - 1; i++) {
            for (int j = 0; j < matrix[i].length - 1; j++) {
                if (matrix[i][j] == '#') {
                    squareCount = squareCount + checkSquares(i, j);
                }
            }
        }

        System.out.println("Total number of squares found: " + squareCount);

        System.out.println();
        System.out.println("============ Part 2 ============");

        squareCount = 0;

        for (int i = 0; i < matrix.length - 1; i++) {
            for (int j = 0; j < matrix[i].length - 1; j++) {
                if (matrix[i][j] == '#') {
                    squareCount = squareCount + checkSquares(i, j);
                }
            }
        }

        System.out.println("Total number of squares found: " + squareCount);
    }

    private int checkSquares(int i, int j) {
        int count = 0;
        int k = 1;

        while (i + k < height && j + k < width) {
            if (matrix[i + k][j] == '#' && matrix[i][j + k] == '#' && matrix[i + k][j + k] == '#') {
                count++;
            }

            int r = 1;

            while (i + k + r < height && j + k < width && j - r >= 0) {
                if (matrix[i + r][j + k] == '#' && matrix[i + r + k][j + k - r] == '#' && matrix[i + k][j - r] == '#') {
                    count++;
                }

                r++;
            }

            k++;
        }

        return count;
    }

}
