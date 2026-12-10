package aoc.puzzles.twentysix;

import aoc.common.PuzzleSolverV2;
import org.joml.Vector2i;

import java.util.*;

class D10 extends PuzzleSolverV2<D10.Data> {

    private static final String TETS_INPUT = """
            ###################
            #@#...#@....#@....#
            #.#.#.#.###.#.#####
            #...#.#.#.#.#.#...#
            #.#####.#.#.#.#.#.#
            #....S#...#S#...#S#
            ###################
            
            #########################
            #@..#.#@....#@..#.#@....#
            #.###.#.#####.#.#.#####.#
            #.....#.#...#.#.#.#.#...#
            #####.#.#.###.###.#.#.###
            #....S#....S#....S#....S#
            #########################
            
            #########################
            #@..#...#@....#.#@......#
            #.#.#.#.#.#####.#.#.#####
            #.#...#.#.#.....#.#.....#
            #.#######.#.###.#.#####.#
            #...#...#.#...#.#.#...#.#
            #.#.#.###.###.#.#.###.#.#
            #.#....S#.....#S#...#..S#
            #########################""";

    record Data(List<Labyrinth> labyrinths) {}

    record Labyrinth(
            char[][] map,
            int[][] distances,
            Set<Vector2i> shelters,
            List<Vector2i> bots
    ) {

        public static Labyrinth create(ArrayList<String> acc) {
            var n = acc.size();
            var m = acc.getFirst().length();
            var shelters = new HashSet<Vector2i>();
            var bots = new ArrayList<Vector2i>();
            var map = new char[n][m];

            for (var i = 0; i < n; i++) {
                for (var j = 0; j < m; j++) {
                    var cell = acc.get(i).charAt(j);
                    map[i][j] = cell;
                    if (cell == 'S') {
                        shelters.add(new Vector2i(j, i));
                        map[i][j] = '.';
                    } else if (cell == '@') {
                        bots.add(new Vector2i(j, i));
                        map[i][j] = '.';
                    }
                }
            }
            var distances = distanceGrid(map, shelters);
            return new Labyrinth(map, distances, shelters, bots);
        }

        private static int[][] distanceGrid(char[][] map, Set<Vector2i> shelters) {
            var distances = new int[map.length][map[0].length];
            var visited = new boolean[map.length][map[0].length];
            for (var shelter : shelters) {
                var step = 0;
                var queue = List.of(shelter);
                while (!queue.isEmpty()) {
                    var nextQueue = new ArrayList<Vector2i>();
                    for (var p : queue) {
                        distances[p.y][p.x] = step;

                        for (var dir : directions) {
                            var q = move(p, dir, map);
                            if (p.equals(q)) {
                                continue;
                            }
                            if (!visited[q.y][q.x]) {
                                visited[q.y][q.x] = true;
                                nextQueue.add(q);
                            }
                        }
                    }
                    queue = nextQueue;
                    step++;
                }
            }
            return distances;
        }
    }

    @Override
    public Data parseInput(List<String> input) {
        var labyrinths = new ArrayList<Labyrinth>();
        var acc = new ArrayList<String>();

//                input = Arrays.stream(TETS_INPUT.split("\n")).toList();

        for (var x = 0; x < input.size(); x++) {
            var line = input.get(x);
            if (line.isEmpty() || x == input.size() - 1) {
                var lab = Labyrinth.create(acc);
                labyrinths.add(lab);
                acc = new ArrayList<>();
                continue;
            }
            acc.add(line);
        }
        return new Data(labyrinths);
    }

    // Too low:     354779136 (int too small)
    // Ans:       39009484800

    @Override
    public Object part1(Data data) {
        return data.labyrinths
                .stream()
                .mapToLong(lab -> lab.bots.stream().mapToInt(bot -> lab.distances[bot.y][bot.x]).sum())
                .reduce(1, (x, y) -> x * y);
    }

    // Too high: 823350528
    // Ans:      805711872

    @Override
    public Object part2(Data data) {
        return data.labyrinths.stream().mapToLong(this::navigateSynchronouslyToShelters).reduce(1, (x, y) -> x * y);
    }

    record State(List<Vector2i> bots, int steps, int estimate) {}

    private static final List<Vector2i> directions = List.of(
            new Vector2i(1, 0),
            new Vector2i(-1, 0),
            new Vector2i(0, 1),
            new Vector2i(0, -1)
    );

    private long navigateSynchronouslyToShelters(Labyrinth lab) {
        var queue = new PriorityQueue<State>(Comparator.comparingInt(s -> s.steps + s.estimate));
        queue.add(new State(lab.bots, 0, estimate(lab.bots, lab.distances)));

        var visited = new HashSet<List<Vector2i>>();

        while (!queue.isEmpty()) {
            var current = queue.remove();
            if (visited.contains(current.bots)) {
                continue;
            }
            visited.add(current.bots);

            if (lab.shelters.containsAll(current.bots)) {
                return current.steps;
            }
            for (var dir : directions) {
                var nextBots = current.bots.stream().map(bot -> move(bot, dir, lab.map)).toList();
                if (visited.contains(nextBots)) {
                    continue;
                }
                queue.add(new State(nextBots, current.steps + 1, estimate(nextBots, lab.distances)));
            }
        }
        throw new RuntimeException("Failed");
    }

    private static Vector2i move(Vector2i current, Vector2i dir, char[][] map) {
        var next = new Vector2i(current).add(dir);
        try {
            if (map[next.y][next.x] == '.') {
                return next;
            }
        } catch (IndexOutOfBoundsException _) {
            // Ignore
        }
        return current;
    }

    private static int estimate(List<Vector2i> bots, int[][] distances) {
        return bots.stream().mapToInt(p -> distances[p.y][p.x]).max().orElse(0);
    }

}
