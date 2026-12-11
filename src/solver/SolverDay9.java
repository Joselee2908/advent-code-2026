package solver;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;
import java.util.List;

public class SolverDay9 implements ISolver {

    private static final int[] PIPE_MASKS = {5, 10, 6, 12, 3, 9};
    private static final char[] PIPE_CHARS = {'|', '-', 'F', '7', 'L', 'J'};
    private static final int[] OPPOSITE = {2, 3, 0, 1};
    private static final int[] DIRECTION_MASKS = {1, 2, 4, 8};

    private char[][] grid;

    public void solve() throws IOException {

        List<String> lines = Files.readAllLines(Path.of("resources", "input9.txt"));

        grid = new char[lines.size()][];
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            grid[i] = line.toCharArray();
        }

        System.out.println("============ Part 1 ============");

        resolveGrid();
        long microseconds = calculateMicroseconds();
        System.out.println("Total microseconds: " + microseconds);

        System.out.println();
        System.out.println("============ Part 2 ============");

        if (!resolveSingleLoop()) {
            throw new IllegalStateException("Could not complete the board as one connected loop");
        }

        System.out.println("Total microseconds: " + calculateMicroseconds());
    }

    private boolean resolveSingleLoop() {
        int rows = grid.length;
        int columns = grid[0].length;
        int cellCount = rows * columns;
        int[] neighbors = new int[cellCount * 4];
        Arrays.fill(neighbors, -1);

        int nonDamagedCellCount = 0;
        byte[] domains = new byte[cellCount];
        for (int row = 0; row < rows; row++) {
            for (int column = 0; column < columns; column++) {
                int cell = row * columns + column;
                if (grid[row][column] == '#') {
                    continue;
                }

                if (row > 0 && grid[row - 1][column] != '#') neighbors[cell * 4] = cell - columns;
                if (column < columns - 1 && grid[row][column + 1] != '#') neighbors[cell * 4 + 1] = cell + 1;
                if (row < rows - 1 && grid[row + 1][column] != '#') neighbors[cell * 4 + 2] = cell + columns;
                if (column > 0 && grid[row][column - 1] != '#') neighbors[cell * 4 + 3] = cell - 1;
            }
        }

        for (int row = 0; row < rows; row++) {
            for (int column = 0; column < columns; column++) {
                int cell = row * columns + column;
                char value = grid[row][column];
                if (value == '#') {
                    continue;
                }
                nonDamagedCellCount++;
                int domain = value == '.'
                        ? (1 << PIPE_MASKS.length) - 1
                        : domainForPipe(value);
                for (int candidate = 0; candidate < PIPE_MASKS.length; candidate++) {
                    if ((domain & (1 << candidate)) == 0) {
                        continue;
                    }
                    for (int direction = 0; direction < 4; direction++) {
                        if (neighbors[cell * 4 + direction] == -1
                                && (PIPE_MASKS[candidate] & DIRECTION_MASKS[direction]) != 0) {
                            domain &= ~(1 << candidate);
                            break;
                        }
                    }
                }
                if (domain == 0) {
                    return false;
                }
                domains[cell] = (byte) domain;
            }
        }

        Deque<SearchFrame> decisions = new ArrayDeque<>();
        while (true) {
            if (propagate(domains, neighbors)
                    && hasOneLoopPotential(domains, neighbors, nonDamagedCellCount)) {
                int nextCell = selectUnresolvedCell(domains);
                if (nextCell == -1) {
                    for (int cell = 0; cell < cellCount; cell++) {
                        if (domains[cell] != 0) {
                            grid[cell / columns][cell % columns] =
                                    PIPE_CHARS[Integer.numberOfTrailingZeros(domains[cell] & 0xff)];
                        }
                    }
                    return true;
                }
                decisions.push(new SearchFrame(domains.clone(), nextCell, domains[nextCell] & 0xff));
            }

            if (!tryNextChoice(decisions, domains)) {
                return false;
            }
        }
    }

    private boolean propagate(byte[] domains, int[] neighbors) {
        int cellCount = domains.length;
        int[] queue = new int[cellCount * 4];
        boolean[] queued = new boolean[cellCount * 4];
        int head = 0;
        int tail = 0;
        int queuedCount = 0;

        for (int cell = 0; cell < cellCount; cell++) {
            if (domains[cell] == 0) {
                continue;
            }
            for (int direction = 0; direction < 4; direction++) {
                if (neighbors[cell * 4 + direction] != -1) {
                    int arc = cell * 4 + direction;
                    queue[tail] = arc;
                    tail = (tail + 1) % queue.length;
                    queued[arc] = true;
                    queuedCount++;
                }
            }
        }

        while (queuedCount > 0) {
            int arc = queue[head];
            head = (head + 1) % queue.length;
            queued[arc] = false;
            queuedCount--;

            int cell = arc / 4;
            int direction = arc % 4;
            int neighbor = neighbors[arc];
            int oldDomain = domains[cell] & 0xff;
            int revisedDomain = oldDomain;

            for (int candidate = 0; candidate < PIPE_MASKS.length; candidate++) {
                if ((oldDomain & (1 << candidate)) == 0) {
                    continue;
                }

                boolean connects = (PIPE_MASKS[candidate] & DIRECTION_MASKS[direction]) != 0;
                boolean hasSupport = false;
                int neighborDomain = domains[neighbor] & 0xff;
                for (int neighborCandidate = 0; neighborCandidate < PIPE_MASKS.length; neighborCandidate++) {
                    if ((neighborDomain & (1 << neighborCandidate)) == 0) {
                        continue;
                    }
                    boolean neighborConnects = (PIPE_MASKS[neighborCandidate]
                            & DIRECTION_MASKS[OPPOSITE[direction]]) != 0;
                    if (connects == neighborConnects) {
                        hasSupport = true;
                        break;
                    }
                }
                if (!hasSupport) {
                    revisedDomain &= ~(1 << candidate);
                }
            }

            if (revisedDomain == 0) {
                return false;
            }
            if (revisedDomain != oldDomain) {
                domains[cell] = (byte) revisedDomain;
                for (int neighborDirection = 0; neighborDirection < 4; neighborDirection++) {
                    int otherCell = neighbors[cell * 4 + neighborDirection];
                    if (otherCell == -1 || otherCell == neighbor) {
                        continue;
                    }
                    int affectedArc = otherCell * 4 + OPPOSITE[neighborDirection];
                    if (!queued[affectedArc]) {
                        queue[tail] = affectedArc;
                        tail = (tail + 1) % queue.length;
                        queued[affectedArc] = true;
                        queuedCount++;
                    }
                }
            }
        }
        return true;
    }

    private boolean hasOneLoopPotential(byte[] domains, int[] neighbors, int cellCount) {
        int[] possibleParent = new int[domains.length];
        int[] possibleSize = new int[domains.length];
        int[] forcedParent = new int[domains.length];
        int[] forcedSize = new int[domains.length];
        Arrays.fill(possibleParent, -1);
        Arrays.fill(forcedParent, -1);

        for (int cell = 0; cell < domains.length; cell++) {
            if (domains[cell] != 0) {
                possibleParent[cell] = cell;
                possibleSize[cell] = 1;
                forcedParent[cell] = cell;
                forcedSize[cell] = 1;
            }
        }

        for (int cell = 0; cell < domains.length; cell++) {
            if (domains[cell] == 0) {
                continue;
            }
            for (int direction = 1; direction <= 2; direction++) {
                int neighbor = neighbors[cell * 4 + direction];
                if (neighbor == -1) {
                    continue;
                }

                if (hasPort(domains[cell], direction)
                        && hasPort(domains[neighbor], OPPOSITE[direction])) {
                    union(possibleParent, possibleSize, cell, neighbor);
                }

                if (hasPortAlways(domains[cell], direction)
                        && hasPortAlways(domains[neighbor], OPPOSITE[direction])) {
                    if (!union(forcedParent, forcedSize, cell, neighbor)
                            && forcedSize[find(forcedParent, cell)] != cellCount) {
                        return false;
                    }
                }
            }
        }

        int possibleRoot = -1;
        for (int cell = 0; cell < domains.length; cell++) {
            if (domains[cell] == 0) {
                continue;
            }
            int root = find(possibleParent, cell);
            if (possibleRoot == -1) {
                possibleRoot = root;
            } else if (possibleRoot != root) {
                return false;
            }
        }
        return true;
    }

    private boolean union(int[] parents, int[] sizes, int first, int second) {
        int firstRoot = find(parents, first);
        int secondRoot = find(parents, second);
        if (firstRoot == secondRoot) {
            return false;
        }
        if (sizes[firstRoot] < sizes[secondRoot]) {
            int temporary = firstRoot;
            firstRoot = secondRoot;
            secondRoot = temporary;
        }
        parents[secondRoot] = firstRoot;
        sizes[firstRoot] += sizes[secondRoot];
        return true;
    }

    private int find(int[] parents, int cell) {
        if (parents[cell] != cell) {
            parents[cell] = find(parents, parents[cell]);
        }
        return parents[cell];
    }

    private boolean hasPort(byte domain, int direction) {
        int candidates = domain & 0xff;
        for (int candidate = 0; candidate < PIPE_MASKS.length; candidate++) {
            if ((candidates & (1 << candidate)) != 0
                    && (PIPE_MASKS[candidate] & DIRECTION_MASKS[direction]) != 0) {
                return true;
            }
        }
        return false;
    }

    private boolean hasPortAlways(byte domain, int direction) {
        int candidates = domain & 0xff;
        for (int candidate = 0; candidate < PIPE_MASKS.length; candidate++) {
            if ((candidates & (1 << candidate)) != 0
                    && (PIPE_MASKS[candidate] & DIRECTION_MASKS[direction]) == 0) {
                return false;
            }
        }
        return true;
    }

    private int selectUnresolvedCell(byte[] domains) {
        int selectedCell = -1;
        int smallestDomain = PIPE_MASKS.length + 1;
        for (int cell = 0; cell < domains.length; cell++) {
            int candidateCount = Integer.bitCount(domains[cell] & 0xff);
            if (candidateCount > 1 && candidateCount < smallestDomain) {
                selectedCell = cell;
                smallestDomain = candidateCount;
            }
        }
        return selectedCell;
    }

    private boolean tryNextChoice(Deque<SearchFrame> decisions, byte[] domains) {
        while (!decisions.isEmpty()) {
            SearchFrame decision = decisions.peek();
            if (decision.remainingChoices != 0) {
                System.arraycopy(decision.domainsBeforeChoice, 0, domains, 0, domains.length);
                int choice = Integer.lowestOneBit(decision.remainingChoices);
                decision.remainingChoices &= ~choice;
                domains[decision.cell] = (byte) choice;
                return true;
            }
            decisions.pop();
        }
        return false;
    }

    private int domainForPipe(char pipe) {
        for (int candidate = 0; candidate < PIPE_CHARS.length; candidate++) {
            if (PIPE_CHARS[candidate] == pipe) {
                return 1 << candidate;
            }
        }
        return 0;
    }

    private static final class SearchFrame {
        private final byte[] domainsBeforeChoice;
        private final int cell;
        private int remainingChoices;

        private SearchFrame(byte[] domainsBeforeChoice, int cell, int remainingChoices) {
            this.domainsBeforeChoice = domainsBeforeChoice;
            this.cell = cell;
            this.remainingChoices = remainingChoices;
        }
    }

    private void resolveGrid() {

        boolean keepResolving = true;
        while (keepResolving) {
            int changesMade = 0;

            for (int i = 0; i < grid.length; i++) {
                for (int j = 0; j < grid[i].length; j++) {

                    char c = grid[i][j];
                    if (c == '.') {
                        char newChar = determineNewChar(i, j);
                        if (newChar != c) {
                            grid[i][j] = newChar;
                            changesMade++;
                        }
                    }
                }
            }

            keepResolving = changesMade > 0;
        }
    }

    private char determineNewChar(int i, int j) {
        if (i == 0 && j == 0) return 'F'; // Top-left corner
        if (i == grid.length - 1 && j == 0) return 'L'; // Bottom-left corner
        if (i == 0 && j == grid[i].length - 1) return '7'; // Top-right corner
        if (i == grid.length - 1 && j == grid[i].length - 1) return 'J'; // Bottom-right corner

        // Check the four adjacent cells (up, down, left, right)
        char up = (i > 0) ? grid[i - 1][j] : '#';
        char down = (i < grid.length - 1) ? grid[i + 1][j] : '#';
        char left = (j > 0) ? grid[i][j - 1] : '#';
        char right = (j < grid[i].length - 1) ? grid[i][j + 1] : '#';

        // Determine the new character based on adjacent cells
        if (isLeftBlocked(left) && isRightBlocked(right) && !isTopBlocked(up) && !isDownBlocked(down)) {
            return '|';
        } else if (isTopBlocked(up) && isDownBlocked(down) && !isLeftBlocked(left) && !isRightBlocked(right)) {
            return '-';
        } else if (isTopBlocked(up) && isLeftBlocked(left) && !isRightBlocked(right) && !isDownBlocked(down)) {
            return 'F';
        } else if (isTopBlocked(up) && isRightBlocked(right) && !isLeftBlocked(left) && !isDownBlocked(down)) {
            return '7';
        } else if (isDownBlocked(down) && isLeftBlocked(left) && !isRightBlocked(right) && !isTopBlocked(up)) {
            return 'L';
        } else if (isDownBlocked(down) && isRightBlocked(right) && !isLeftBlocked(left) && !isTopBlocked(up)) {
            return 'J';
        }

        if (shouldBeHorizontal(left, right, up, down)) {
            return '-';
        } else if (shouldBeVertical(left, right, up, down)) {
            return '|';
        } else if (shouldBeF(left, right, up, down)) {
            return 'F';
        } else if (shouldBe7(left, right, up, down)) {
            return '7';
        } else if (shouldBeL(left, right, up, down)) {
            return 'L';
        } else if (shouldBeJ(left, right, up, down)) {
            return 'J';
        }

        // If it cannot determine a new character, return the original character
        return '.';
    }

    private long calculateMicroseconds() {
        long total = 0;
        for (int i = 0; i < grid.length; i++) {
            for (int j = 0; j < grid[i].length; j++) {
                char c = grid[i][j];
                int positionFactor = calculatePositionFactor(i, j);
                int baseMicroseconds = getBaseMicroseconds(c);
                total += (long) baseMicroseconds * positionFactor;
            }
        }
        return total;
    }

    private int calculatePositionFactor(int i, int j) {
        return 1 + i + j * 1000;
    }

    private int getBaseMicroseconds(char c) {
        return switch (c) {
            case '|' -> 2;
            case '-' -> 3;
            case 'F' -> 5;
            case '7' -> 7;
            case 'L' -> 11;
            case 'J' -> 13;
            default -> 0; // For any other character, return 0 microseconds
        };
    }

    private boolean isTopBlocked(char top) {
        return top == '#' || top == 'L' || top == 'J' || top == '-';
    }

    private boolean isLeftBlocked(char left) {
        return left == '#' || left == '|' || left == 'J' || left == '7';
    }

    private boolean isRightBlocked(char right) {
        return right == '#' || right == '|' || right == 'L' || right == 'F';
    }

    private boolean isDownBlocked(char down) {
        return down == '#' || down == 'F' || down == '7' || down == '-';
    }

    private boolean shouldBeHorizontal(char left, char right, char top, char down) {
        return (!isLeftBlocked(left) && left != '.')
                && (!isRightBlocked(right) && right != '.');
    }

    private boolean shouldBeVertical(char left, char right, char top, char down) {
        return (!isTopBlocked(top) && top != '.')
                && (!isDownBlocked(down) && down != '.');
    }

    private boolean shouldBeF(char left, char right, char top, char down) {
        return (!isRightBlocked(right) && right != '.')
                && (!isDownBlocked(down) && down != '.');
    }

    private boolean shouldBe7(char left, char right, char top, char down) {
        return (!isLeftBlocked(left) && left != '.')
                && (!isDownBlocked(down) && down != '.');
    }

    private boolean shouldBeL(char left, char right, char top, char down) {
        return (!isRightBlocked(right) && right != '.')
                && (!isTopBlocked(top) && top != '.');
    }

    private boolean shouldBeJ(char left, char right, char top, char down) {
        return (!isLeftBlocked(left) && left != '.')
                && (!isTopBlocked(top) && top != '.');
    }
}
