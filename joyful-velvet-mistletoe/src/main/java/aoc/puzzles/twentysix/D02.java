package aoc.puzzles.twentysix;

import aoc.common.InputUtil;
import aoc.common.PuzzleSolver;

import java.util.HashMap;
import java.util.Map;

public class D02 extends PuzzleSolver<char[]> {

    private static final char[] WAYPOINTS = "roygbvroygbvroygbvroygbvroygbvroygbvroygbvroygbv".toCharArray();

    @Override
    public char[] parseInput() {
        return InputUtil.getInput(2026, 2).getFirst().toCharArray();
    }

    @Override
    public long part1(char[] program) {
        var distance = 0;
        for (var p : program) {
            distance += distanceToNextWaypoint(p, distance);
        }
        return distance;
    }

    @Override
    public long part2(char[] program) {
        var options = new HashMap<Character, Integer>();
        for (var p : program) {
            options.computeIfPresent(p, (_, v) -> v + 1);
            options.putIfAbsent(p, 1);
        }
        var distance = 0;
        while (!options.isEmpty()) {
            distance += distanceToNextBest(distance, options);
        }
        return distance;
    }

    private int distanceToNextWaypoint(char waypoint, int start) {
        for (var i = 1; i < WAYPOINTS.length; i++) {
            var sample = WAYPOINTS[(start + i) % WAYPOINTS.length];
            if (sample == waypoint) {
                return i;
            }
        }
        throw new IllegalArgumentException("Waypoint not found");
    }

    private int distanceToNextBest(int start, Map<Character, Integer> options) {
        var bestWaypoint = 'x';
        var bestDistance = -1;

        for (var waypoint : options.keySet()) {
            var distance = distanceToNextWaypoint(waypoint, start);
            if (distance > bestDistance) {
                bestWaypoint = waypoint;
                bestDistance = distance;
            }
        }

        if (bestWaypoint == 'x') {
            throw new IllegalArgumentException("Failed to find best waypoint");
        }

        var count = options.get(bestWaypoint);
        if (count == 1) {
            options.remove(bestWaypoint);
        } else {
            options.put(bestWaypoint, count - 1);
        }
        return bestDistance;
    }
}
