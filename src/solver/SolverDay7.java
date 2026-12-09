package solver;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class SolverDay7 implements ISolver {

    private List<String> input;
    private final Map<String, Point> coords = new HashMap<>();

    private final String isAtPattern = "^(\\w+) is at ([+-]?\\d+),([+-]?\\d+)$";
    private final String isBetweenPattern = "^(\\w+) is between (\\w+) and (\\w+)$";
    private final String isFromPattern = "^(\\w+) is ([+-]?\\d+),([+-]?\\d+) from (\\w+)$";

    public void solve() throws IOException {
        input = Files.readAllLines(Path.of("resources", "input7.txt"));

        System.out.println("============ Part 1 ============");

        resolveCoordinates("SHOVEL");
        Point shovelCoords = coords.get("SHOVEL");

        System.out.println("Shovel is at: " + shovelCoords.x + "," + shovelCoords.y);

        System.out.println();
        System.out.println("============ Part 2 ============");

        resolveCoordinatesPart2("X");
        Point XCoords = coords.get("X");

        System.out.println("X is at: " + XCoords.x + "," + XCoords.y);

    }

    private void resolveCoordinates(String target) {
        Stack<String> commandStack = new Stack<>();

        commandStack.push(findCommand(target));

        while (!commandStack.isEmpty()) {
            String command = commandStack.peek();

            if (command.matches(isAtPattern)) {
                String[] parts = command.split(" ");
                String name = parts[0];

                if (coords.containsKey(name)) {
                    commandStack.pop();
                    continue;
                }

                int x = Integer.parseInt(parts[3].split(",")[0]);
                int y = Integer.parseInt(parts[3].split(",")[1]);

                coords.put(name, new Point(x, y));
                commandStack.pop();
            }
            else if (command.matches(isBetweenPattern)) {
                String[] parts = command.split(" ");
                String name = parts[0];
                String name1 = parts[3];
                String name2 = parts[5];

                if (coords.containsKey(name1) && coords.containsKey(name2)) {
                    Point p1 = coords.get(name1);
                    Point p2 = coords.get(name2);

                    int x = (p1.x + p2.x) / 2;
                    int y = (p1.y + p2.y) / 2;

                    coords.put(name, new Point(x, y));
                    commandStack.pop();
                }
                else {
                    for (String relatedName : List.of(name1, name2)) {
                        if (!coords.containsKey(relatedName)) {
                            String relatedCommand = findCommand(relatedName);
                            if (commandStack.contains(relatedCommand)) {
                                throw new IllegalStateException(
                                        "Circular reference while resolving " + name);
                            }
                            commandStack.push(relatedCommand);
                        }
                    }
                }
            }
            else if (command.matches(isFromPattern)) {
                String[] parts = command.split(" ");
                String name = parts[0];
                int dx = Integer.parseInt(parts[2].split(",")[0]);
                int dy = Integer.parseInt(parts[2].split(",")[1]);
                String referenceName = parts[4];

                if (coords.containsKey(referenceName)) {
                    Point referencePoint = coords.get(referenceName);
                    int x = referencePoint.x + dx;
                    int y = referencePoint.y + dy;

                    coords.put(name, new Point(x, y));
                    commandStack.pop();
                }
                else {
                    String relatedCommand = findCommand(referenceName);
                    if (commandStack.contains(relatedCommand)) {
                        throw new IllegalStateException(
                                "Circular reference while resolving " + name);
                    }
                    commandStack.push(relatedCommand);
                }
            }
            else {
                throw new IllegalArgumentException("Unrecognized command: " + command);
            }
        }
    }

    private void resolveCoordinatesPart2(String target) {
        Queue<String> pendingNames = new ArrayDeque<>();
        Set<String> discoveredNames = new HashSet<>();
        Set<String> relevantCommands = new LinkedHashSet<>();
        pendingNames.add(target);

        while (!pendingNames.isEmpty()) {
            String name = pendingNames.remove();
            if (!discoveredNames.add(name)) {
                continue;
            }

            for (String command : findCommand2(name)) {
                if (relevantCommands.add(command)) {
                    pendingNames.addAll(getCommandParticipants(command));
                }
            }
        }
        if (relevantCommands.isEmpty()) {
            throw new IllegalArgumentException("No command found involving: " + target);
        }

        Map<String, Integer> variableIndices = new HashMap<>();
        for (String command : relevantCommands) {
            for (String participant : getCommandParticipants(command)) {
                variableIndices.computeIfAbsent(participant, ignored -> variableIndices.size());
            }
        }

        int variableCount = variableIndices.size();
        // One equation per command; the last columns hold the x/y right-hand sides.
        List<double[]> equations = new ArrayList<>();
        for (String command : relevantCommands) {
            String[] parts = command.split(" ");
            double[] equation = new double[variableCount + 2];

            if (command.matches(isAtPattern)) {
                equation[variableIndices.get(parts[0])] = 1;
                equation[variableCount] = Integer.parseInt(parts[3].split(",")[0]);
                equation[variableCount + 1] = Integer.parseInt(parts[3].split(",")[1]);
            }
            else if (command.matches(isBetweenPattern)) {
                equation[variableIndices.get(parts[0])] = 2;
                equation[variableIndices.get(parts[3])] -= 1;
                equation[variableIndices.get(parts[5])] -= 1;
            }
            else if (command.matches(isFromPattern)) {
                equation[variableIndices.get(parts[0])] = 1;
                equation[variableIndices.get(parts[4])] = -1;
                equation[variableCount] = Integer.parseInt(parts[2].split(",")[0]);
                equation[variableCount + 1] = Integer.parseInt(parts[2].split(",")[1]);
            }
            else {
                throw new IllegalArgumentException("Unrecognized command: " + command);
            }

            equations.add(equation);
        }

        double[][] matrix = equations.toArray(new double[0][]);
        int rank = 0;
        int[] pivotColumns = new int[Math.min(matrix.length, variableCount)];
        final double epsilon = 1e-8;

        for (int column = 0; column < variableCount && rank < matrix.length; column++) {
            int pivotRow = rank;
            for (int row = rank + 1; row < matrix.length; row++) {
                if (Math.abs(matrix[row][column]) > Math.abs(matrix[pivotRow][column])) {
                    pivotRow = row;
                }
            }
            if (Math.abs(matrix[pivotRow][column]) < epsilon) {
                continue;
            }

            double[] temp = matrix[rank];
            matrix[rank] = matrix[pivotRow];
            matrix[pivotRow] = temp;

            double pivot = matrix[rank][column];
            for (int c = column; c < variableCount + 2; c++) {
                matrix[rank][c] /= pivot;
            }

            for (int row = 0; row < matrix.length; row++) {
                if (row == rank) {
                    continue;
                }
                double factor = matrix[row][column];
                if (Math.abs(factor) < epsilon) {
                    continue;
                }
                for (int c = column; c < variableCount + 2; c++) {
                    matrix[row][c] -= factor * matrix[rank][c];
                }
            }

            pivotColumns[rank] = column;
            rank++;
        }

        for (int row = rank; row < matrix.length; row++) {
            boolean zeroRow = true;
            for (int column = 0; column < variableCount; column++) {
                if (Math.abs(matrix[row][column]) >= epsilon) {
                    zeroRow = false;
                    break;
                }
            }
            if (zeroRow && (Math.abs(matrix[row][variableCount]) >= epsilon
                    || Math.abs(matrix[row][variableCount + 1]) >= epsilon)) {
                throw new IllegalStateException("Inconsistent coordinate commands involving " + target);
            }
        }

        int targetIndex = variableIndices.get(target);
        int targetRow = -1;
        boolean[] pivotColumn = new boolean[variableCount];
        for (int row = 0; row < rank; row++) {
            pivotColumn[pivotColumns[row]] = true;
            if (pivotColumns[row] == targetIndex) {
                targetRow = row;
            }
        }
        if (targetRow < 0) {
            throw new IllegalStateException(
                    "Could not uniquely resolve coordinates for " + target);
        }
        for (int column = 0; column < variableCount; column++) {
            if (!pivotColumn[column] && Math.abs(matrix[targetRow][column]) >= epsilon) {
                throw new IllegalStateException(
                        "Could not uniquely resolve coordinates for " + target);
            }
        }

        double x = matrix[targetRow][variableCount];
        double y = matrix[targetRow][variableCount + 1];
        long roundedX = Math.round(x);
        long roundedY = Math.round(y);
        if (Math.abs(x - roundedX) >= epsilon || Math.abs(y - roundedY) >= epsilon
                || roundedX < Integer.MIN_VALUE || roundedX > Integer.MAX_VALUE
                || roundedY < Integer.MIN_VALUE || roundedY > Integer.MAX_VALUE) {
            throw new IllegalStateException("Resolved coordinates for " + target + " are not integers");
        }
        coords.put(target, new Point((int) roundedX, (int) roundedY));
    }

    private List<String> getCommandParticipants(String command) {
        String[] parts = command.split(" ");
        if (command.matches(isAtPattern)) {
            return List.of(parts[0]);
        }
        if (command.matches(isBetweenPattern)) {
            return List.of(parts[0], parts[3], parts[5]);
        }
        if (command.matches(isFromPattern)) {
            return List.of(parts[0], parts[4]);
        }
        throw new IllegalArgumentException("Unrecognized command: " + command);
    }

    private String findCommand(String name) {
        return input.stream()
                .filter(command -> command.startsWith(name + " "))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "No command found for: " + name));
    }

    private List<String> findCommand2(String name) {
        return input.stream()
                .filter(command -> {
                    String[] parts = command.split(" ");
                    if (command.matches(isAtPattern)) {
                        return parts[0].equals(name);
                    }
                    if (command.matches(isBetweenPattern)) {
                        return parts[0].equals(name)
                                || parts[3].equals(name)
                                || parts[5].equals(name);
                    }
                    if (command.matches(isFromPattern)) {
                        return parts[0].equals(name) || parts[4].equals(name);
                    }
                    return false;
                })
                .toList();
    }

    public record Point(int x, int y) {}

}
