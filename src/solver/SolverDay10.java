package solver;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class SolverDay10 implements ISolver {

    private List<char[][]> grids = new ArrayList<>();

    private char[][] currentGrid;
    private List<Map<Point, Integer>> currentDistances;

    public void solve() throws IOException {

        List<String> lines = Files.readAllLines(Path.of("resources", "input10.txt"));
        readGrids(lines);

        System.out.println("============ Part 1 ============");

        List<Integer> results = new ArrayList<>();

        int gridCount = 1;
        for (char[][] grid : grids) {
            currentGrid = grid;
            System.out.println("Grid " + gridCount + ":");
            results.add(calculateFewestInstructions());
            ++gridCount;
        }

        System.out.println("Result: " + results.stream().mapToLong(Integer::intValue).reduce(1, (a, b) -> a * b));

        System.out.println();
        System.out.println("============ Part 2 ============");

        results = new ArrayList<>();
        gridCount = 1;

        for (char[][] grid : grids) {
            currentGrid = grid;
            currentDistances = getDistancesToAllShelters(getLocationsFor('S'));
            System.out.println("Grid " + gridCount + ":");
            results.add(calculateFewestInstructionsBroadcastMode());
            ++gridCount;
        }

        System.out.println("Result: " + results.stream().mapToLong(Integer::intValue).reduce(1, (a, b) -> a * b));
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

        grids.add(convertToGrid(grid));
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

    private List<Point> getLocationsFor(char c) {
        List<Point> points = new ArrayList<>();

        for (int i = 0; i < currentGrid.length; i++) {
            for (int j = 0; j < currentGrid[0].length; j++) {
                if (currentGrid[i][j] == c) {
                    points.add(new Point(i, j));
                }
            }
        }

        return points;
    }

    private List<Map<Point, Integer>> getDistancesToAllShelters(List<Point> shelters) {
        List<Map<Point, Integer>> distances = new ArrayList<>();
        shelters.forEach(s -> distances.add(dijkstra(s)));
        return distances;
    }

    private int calculateFewestInstructions() {
        int fewestInstructions = 0;

        List<Point> robots = getLocationsFor('@');
        List<Point> shelters = getLocationsFor('S');

        for (int i = 0; i < robots.size(); i++) {
            Point robot = robots.get(i);
            Point shelter = shelters.get(i);
            int distance = dijkstra(robot).get(shelter);
            fewestInstructions += distance;
        }

        System.out.println("Fewest instructions for this grid: " + fewestInstructions);
        return fewestInstructions;
    }

    private int calculateFewestInstructionsBroadcastMode() {
        State start = new State(getLocationsFor('@'), 0);
        int minSteps = getMinSteps(start);
        System.out.println("Fewest instructions for this grid: " + minSteps);
        return minSteps;
    }

    private boolean complete(State state) {
        return state.robots().stream().allMatch(r -> currentGrid[r.row][r.col] == 'S');
    }

    private int getMinSteps(State start) {
        PriorityQueue<State> queue = new PriorityQueue<>(
                Comparator.comparingInt(s -> s.distance() + heuristic(s)));
        Map<State, Integer> visited = new HashMap<>();
        queue.add(start);
        visited.put(start, 0);
        int minDistance = Integer.MAX_VALUE;

        while (!queue.isEmpty()) {
            State current = queue.poll();

            if (complete(current)) {
                minDistance = current.distance();
                queue.clear();
            } else {
                List<State> neighbours = getNeighbours(current);
                for (State neighbour : neighbours) {
                    if (visited.containsKey(neighbour)) {
                        int distance = visited.get(neighbour);
                        if (distance > neighbour.distance()) {
                            visited.put(neighbour, neighbour.distance());
                            queue.add(neighbour);
                        }
                    } else {
                        visited.put(neighbour, neighbour.distance());
                        queue.add(neighbour);
                    }
                }
            }
        }

        return minDistance;
    }

    private int heuristic(State state) {
        int max = 0;
        for (int i = 0; i < state.robots().size(); i++) {
            Map<Point, Integer> distances = currentDistances.get(i);
            int distance = distances.get(state.robots().get(i));
            if (distance > max) {
                max = distance;
            }
        }
        return max;
    }

    private List<State> getNeighbours(State state) {
        List<Point> robots = state.robots();
        List<State> neighbours = new ArrayList<>();

        for (int[] dir : new int[][]{{-1, 0}, {1, 0}, {0, -1}, {0, 1}}) {
            List<Point> dRobots = new ArrayList<>();
            for (Point robot : robots) {
                int x = robot.row() + dir[0];
                int y = robot.col() + dir[1];
                dRobots.add(isValidMove(x, y) ? new Point(x, y) : robot);
            }
            neighbours.add(new State(dRobots, state.distance() + 1));
        }
        return neighbours;
    }

    private List<Point> getNeighbours(Point point) {
        List<Point> neighbours = new ArrayList<>();

        for (int[] dir : new int[][]{{-1, 0}, {1, 0}, {0, -1}, {0, 1}}) {
            int x = point.row + dir[0];
            int y = point.col + dir[1];

            if (isValidMove(x, y)) {
                neighbours.add(new Point(x, y));
            }
        }

        return neighbours;
    }

    private Map<Point, Integer> dijkstra(Point robot) {
        PriorityQueue<Point> queue = new PriorityQueue<>();
        Map<Point, Integer> distances = new HashMap<>();

        queue.offer(robot);
        distances.put(robot, 0);

        while (!queue.isEmpty()) {
            Point current = queue.poll();
            int dist = distances.get(current);

            List<Point> neighbours = getNeighbours(current);
            for (Point n : neighbours) {
                int ndist = dist + 1;

                if (ndist < distances.getOrDefault(n, Integer.MAX_VALUE)) {
                    distances.put(n, ndist);
                    queue.add(n);
                }
            }
        }

        return distances;
    }

    private boolean isValidMove(int row, int col) {
        return row >= 0 && row < currentGrid.length && col >= 0 && col < currentGrid[0].length && currentGrid[row][col] != '#';
    }

    public record Point(int row, int col) implements Comparable<Point> {

        @Override
        public int compareTo(Point other) {
            return (this.row() == other.row()) ? Integer.compare(this.col(), other.col())
                    : Integer.compare(this.row(), other.row());
        }
    }

    public record State(List<Point> robots, int distance) {

        @Override
        public int hashCode() {
            int prime = 31;
            int result = 1;
            result = prime * result + ((robots == null) ? 0 : robots.hashCode());
            return result;
        }

        @Override
        public boolean equals(Object obj) {
            if (this == obj)
                return true;
            if (obj == null)
                return false;
            if (getClass() != obj.getClass())
                return false;
            State other = (State) obj;
            if (robots == null) {
                if (other.robots != null)
                    return false;
            } else if (!robots.equals(other.robots))
                return false;
            return true;
        }
    }
}
