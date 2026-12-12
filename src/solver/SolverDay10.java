package solver;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class SolverDay10 implements ISolver {

    private List<char[][]> grids = new ArrayList<>();

    public void solve() throws IOException {

        List<String> lines = Files.readAllLines(Path.of("resources", "input10.txt"));
        readGrids(lines);

        System.out.println("============ Part 1 ============");

        List<Integer> results = new ArrayList<>();

        int gridCount = 1;
        for (char[][] grid : grids) {
            System.out.println("Grid " + gridCount + ":");
            results.add(calculateFewestInstructions(grid));
            ++gridCount;
        }

        System.out.println("Result: " + results.stream().reduce(1, (a, b) -> a * b));

        System.out.println();
        System.out.println("============ Part 2 ============");

    }

    private void readGrids(List<String> lines) {
        List<String> grid = new ArrayList<>();

        for (String line : lines) {
            if (line.isEmpty()) {
                grids.add(convertToGrid(grid));
                grid.clear();
            } else {
                grid.add(line);
            }
        }
    }

    private char[][] convertToGrid(List<String> grid) {
        int rows = grid.size();
        int cols = grid.get(0).length();
        char[][] result = new char[rows][cols];

        for (int i = 0; i < rows; i++) {
            result[i] = grid.get(i).toCharArray();
        }

        return result;
    }

    private int calculateFewestInstructions(char[][] grid) {
        int fewestInstructions = 0;

        for (int i = 0; i < grid.length; i++) {
            for (int j = 0; j < grid[i].length; j++) {
                if (grid[i][j] == '@') {
                    int distance = bfs(grid, i, j);
                    System.out.println("Distance from (" + i + ", " + j + ") to nearest exit: " + distance);
                    fewestInstructions += distance;
                }
            }
        }

        System.out.println("Fewest instructions for this grid: " + fewestInstructions);
        return fewestInstructions;
    }

    private int bfs(char[][] grid, int startRow, int startCol) {
        Queue<int[]> queue = new LinkedList<>();
        boolean[][] visited = new boolean[grid.length][grid[0].length];
        queue.add(new int[]{startRow, startCol, 0});
        visited[startRow][startCol] = true;

        while (!queue.isEmpty()) {
            int[] current = queue.poll();
            int row = current[0];
            int col = current[1];
            int distance = current[2];

            if (isExit(grid, row, col)) {
                return distance;
            }

            for (int[] dir : new int[][]{{-1, 0}, {1, 0}, {0, -1}, {0, 1}}) {
                int newRow = row + dir[0];
                int newCol = col + dir[1];

                if (isValidMove(grid, newRow, newCol) && !visited[newRow][newCol]) {
                    visited[newRow][newCol] = true;
                    queue.add(new int[]{newRow, newCol, distance + 1});
                }
            }
        }

        return Integer.MAX_VALUE; // No exit found
    }

    private boolean isExit(char[][] grid, int row, int col) {
        return grid[row][col] == 'S';
    }

    private boolean isValidMove(char[][] grid, int row, int col) {
        return row >= 0 && row < grid.length && col >= 0 && col < grid[0].length && grid[row][col] != '#';
    }
}
