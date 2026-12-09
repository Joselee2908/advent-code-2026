package solver;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.stream.Collectors;

public class SolverDay6 implements ISolver {

    private final Map<Integer, Set<Integer>> graph = new HashMap<>();

    public void solve() throws IOException {

        List<String> lines = Files.readAllLines(Path.of("resources", "input6.txt"));

        for (String line : lines) {
            String[] parts = line.split("-");
            int from = Integer.parseInt(parts[0]);

            graph.putIfAbsent(from, new HashSet<>());

            if (parts.length == 1 || parts[1].isBlank()) {
                continue;
            }

            for (String s : parts[1].split(",")) {
                int to = Integer.parseInt(s);
                graph.putIfAbsent(to, new HashSet<>());
                graph.get(from).add(to);
                graph.get(to).add(from);
            }
        }

        System.out.println("============ Part 1 ============");

        int center = findCenter();
        System.out.println("Center node: " + center);

        System.out.println();
        System.out.println("============ Part 2 ============");

        Map<Integer, Point> relativeCoords = buildGridCoordinates();

        Transform solution = findTransform(relativeCoords);

        Point target = solution.apply(relativeCoords.get(2026));

        System.out.println("Point 2026 at coords: " + target.x + "," + target.y);
    }

    // =====================================================
    // PART 1
    // =====================================================

    private int findCenter() {

        int bestNode = -1;
        int bestEccentricity = Integer.MAX_VALUE;

        for (Integer node : graph.keySet()) {

            Map<Integer, Integer> dist = bfs(node);

            int ecc = Collections.max(dist.values());

            if (ecc < bestEccentricity) {
                bestEccentricity = ecc;
                bestNode = node;
            }
        }

        return bestNode;
    }

    private Map<Integer, Integer> bfs(int start) {

        Map<Integer, Integer> dist = new HashMap<>();
        Queue<Integer> queue = new ArrayDeque<>();

        queue.add(start);
        dist.put(start, 0);

        while (!queue.isEmpty()) {

            int current = queue.poll();

            for (int next : graph.get(current)) {

                if (!dist.containsKey(next)) {

                    dist.put(next, dist.get(current) + 1);
                    queue.add(next);
                }
            }
        }

        return dist;
    }

    // =====================================================
    // PART 2
    // =====================================================

    private Map<Integer, Point> buildGridCoordinates() {

        List<Integer> corners = graph.entrySet()
                .stream()
                .filter(e -> e.getValue().size() == 2)
                .map(Map.Entry::getKey)
                .toList();

        int cornerA = corners.get(0);

        Map<Integer, Integer> dist = bfs(cornerA);

        int opposite = corners.stream()
                .filter(c -> c != cornerA)
                .max(Comparator.comparingInt(dist::get))
                .orElseThrow();

        List<Integer> adjacent = corners.stream()
                .filter(c -> c != cornerA)
                .filter(c -> dist.get(c) < dist.get(opposite))
                .toList();

        int c1 = adjacent.get(0);
        int c2 = adjacent.get(1);

        List<Map<Integer, Point>> candidates = List.of(
                buildCoordinates(cornerA, c1, c2),
                buildCoordinates(cornerA, c2, c1)
        );

        for (Map<Integer, Point> candidate : candidates) {
            try {
                findTransform(candidate);
                return candidate;
            }
            catch (IllegalStateException ignoredEx) {
            }
        }

        throw new IllegalStateException(
                "Could not determine grid orientation");
    }

    private Map<Integer, Point> buildCoordinates(
            int tl,
            int tr,
            int bl) {

        Map<Integer, Integer> dTL = bfs(tl);
        Map<Integer, Integer> dTR = bfs(tr);
        Map<Integer, Integer> dBL = bfs(bl);

        int edge = dTL.get(tr);

        Map<Integer, Point> result = new HashMap<>();

        for (Integer node : graph.keySet()) {

            int a = dTL.get(node);
            int b = dTR.get(node);
            int c = dBL.get(node);

            int x = (a - b + edge) / 2;
            int y = (a - c + edge) / 2;

            result.put(node, new Point(x, y));
        }

        return result;
    }

    private Transform findTransform(Map<Integer, Point> coords) {

        Point p1 = coords.get(1);
        Point p2 = coords.get(2);
        Point p3 = coords.get(3);

        Point expected1 = new Point(47, 30);
        Point expected2 = new Point(29, 59);
        Point expected3 = new Point(56, 35);

        List<Rotation> rotations = List.of(
                Rotation.IDENTITY,
                Rotation.R90,
                Rotation.R180,
                Rotation.R270,
                Rotation.FLIP_X,
                Rotation.FLIP_Y,
                Rotation.DIAGONAL,
                Rotation.ANTI_DIAGONAL
        );

        for (Rotation rotation : rotations) {

            Point r1 = rotation.apply(p1);

            int dx = expected1.x - r1.x;
            int dy = expected1.y - r1.y;

            Transform transform = new Transform(rotation, dx, dy);

            if (transform.apply(p2).equals(expected2)
                    && transform.apply(p3).equals(expected3)) {

                return transform;
            }
        }

        throw new IllegalStateException("No valid transform found");
    }

    // =====================================================
    // SUPPORT CLASSES
    // =====================================================

    private record Point(int x, int y) {
    }

    private enum Rotation {

        IDENTITY {
            public Point apply(Point p) {
                return p;
            }
        },
        R90 {
            public Point apply(Point p) {
                return new Point(p.y, -p.x);
            }
        },
        R180 {
            public Point apply(Point p) {
                return new Point(-p.x, -p.y);
            }
        },
        R270 {
            public Point apply(Point p) {
                return new Point(-p.y, p.x);
            }
        },
        FLIP_X {
            public Point apply(Point p) {
                return new Point(-p.x, p.y);
            }
        },
        FLIP_Y {
            public Point apply(Point p) {
                return new Point(p.x, -p.y);
            }
        },
        DIAGONAL {
            public Point apply(Point p) {
                return new Point(p.y, p.x);
            }
        },
        ANTI_DIAGONAL {
            public Point apply(Point p) {
                return new Point(-p.y, -p.x);
            }
        };

        public abstract Point apply(Point p);
    }

    private static class Transform {

        private final Rotation rotation;
        private final int dx;
        private final int dy;

        Transform(Rotation rotation, int dx, int dy) {
            this.rotation = rotation;
            this.dx = dx;
            this.dy = dy;
        }

        Point apply(Point p) {

            Point r = rotation.apply(p);

            return new Point(
                    r.x + dx,
                    r.y + dy
            );
        }
    }
}