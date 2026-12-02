package solver;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SolverDay2 implements ISolver {

    public enum Waypoint {
        RED,
        ORANGE,
        YELLOW,
        GREEN,
        BLUE,
        VIOLET
    }

    private Map<Character, Waypoint> waypointMap = new HashMap<>() {{
        put('r', Waypoint.RED);
        put('o', Waypoint.ORANGE);
        put('y', Waypoint.YELLOW);
        put('g', Waypoint.GREEN);
        put('b', Waypoint.BLUE);
        put('v', Waypoint.VIOLET);
    }};

    private int distanceTraveled = 0;
    private Waypoint actualWaypoint = Waypoint.RED;

    public void solve() throws IOException {
        String program = Files.readString(Path.of("resources", "input2.txt"));

        System.out.println(program);
        System.out.println();

        System.out.println("============ Part 1 ============");

        for (char current : program.toCharArray()) {
            move(current);
        }

        System.out.println("Distance traveled: " + distanceTraveled);

        System.out.println();
        System.out.println("============ Part 2 ============");

        actualWaypoint = Waypoint.RED;
        distanceTraveled = 0;

        Map<Waypoint, Integer> frequencies = new HashMap<>();

        for (char current : program.toCharArray()) {
            Waypoint wp = waypointMap.get(current);
            frequencies.put(wp, frequencies.getOrDefault(wp, 0) + 1);
        }

        while (!frequencies.isEmpty()) {
            if (frequencies.containsKey(actualWaypoint)) {
                distanceTraveled = distanceTraveled + frequencies.get(actualWaypoint) * 6;
                frequencies.remove(actualWaypoint);
            }
            else {
                Waypoint nextWaypoint = getFurthestWaypoint(frequencies);
                move(nextWaypoint);

                frequencies.put(nextWaypoint, frequencies.get(nextWaypoint) - 1);
                if (frequencies.get(nextWaypoint) == 0) {
                    frequencies.remove(nextWaypoint);
                }
            }
        }

        System.out.println("Distance traveled: " + distanceTraveled);
    }

    private void move(char direction) {
        Waypoint targetWaypoint = waypointMap.get(direction);
        move(targetWaypoint);
    }

    private void move(Waypoint targetWaypoint) {
        int distance = calculateDistance(actualWaypoint, targetWaypoint);
        distanceTraveled = distanceTraveled + distance;
        actualWaypoint = targetWaypoint;
    }

    private int calculateDistance(Waypoint from, Waypoint to) {
        int fromOrdinal = from.ordinal();
        int toOrdinal = to.ordinal();

        return toOrdinal > fromOrdinal
                ? toOrdinal - fromOrdinal
                : 6 - Math.abs(toOrdinal - fromOrdinal);
    }

    private Waypoint getFurthestWaypoint(Map<Waypoint, Integer> frequencies) {
        int maxDistance = -1;
        Waypoint furthestWaypoint = null;

        for (Waypoint wp : frequencies.keySet()) {
            int distance = calculateDistance(actualWaypoint, wp);
            if (distance > maxDistance) {
                maxDistance = distance;
                furthestWaypoint = wp;
            }
        }

        return furthestWaypoint;
    }
}
