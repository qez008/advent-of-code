package aoc.puzzles.twentysix;

import aoc.common.PuzzleSolverV2;
import aoc.common.VectorUtil;
import org.jetbrains.annotations.Nullable;
import org.jgrapht.Graph;
import org.jgrapht.alg.shortestpath.BFSShortestPath;
import org.jgrapht.graph.DefaultWeightedEdge;
import org.jgrapht.graph.SimpleGraph;
import org.jgrapht.graph.SimpleWeightedGraph;
import org.joml.Vector2i;

import java.util.*;

class D12 extends PuzzleSolverV2<D12.Data> {

    private static final long UNKNOWN = -1;
    private static final long NO_PATH = -2;

    enum Dir {
        N,
        S,
        E,
        W;
    }

    record Room(char name, List<String> recursive, List<String> mundane, Graph<Dir, DefaultWeightedEdge> graph) {

        public char subRoom(Vector2i pos) {
            return recursive().get(pos.y).charAt(pos.x);
        }
    }
    record Data(Map<Character, Room> rooms, int roomSize, Map<Character, Integer> indexMap, Map<Dir, Vector2i> doors) {}

    @Override
    public Data parseInput(List<String> input) {
//        input = Arrays.stream(SAMPLE.split("\n")).toList();

        var map = new HashMap<Character, Room>();
        var indexMap = new HashMap<Character, Integer>();

        Character name = null;
        var mundane = new ArrayList<String>();
        var recursive = new ArrayList<String>();
        var recursiveDone = false;

        Map<Dir, Vector2i> doors = null;
        int n = 0;

        for (String line : input) {
            if (line.contains("Room")) {
                if (name != null) {
                    if (doors == null) {
                        n = mundane.size();
                        doors = Map.of(
                                Dir.N, new Vector2i(n / 2, 0),
                                Dir.S, new Vector2i(n / 2, n - 1),
                                Dir.W, new Vector2i(0, n / 2),
                                Dir.E, new Vector2i(n - 1, n / 2)
                        );
                    }
                    indexMap.put(name, map.size());
                    map.put(name, new Room(name, recursive, mundane, buildGraph(mundane, doors)));
                }
                name = line.split("\"")[1].charAt(0);
                mundane = new ArrayList<>();
                recursive = new ArrayList<>();
                recursiveDone = false;
            } else if (line.isEmpty()) {
                recursiveDone = !recursive.isEmpty();
            } else if (recursiveDone) {
                mundane.add(line);
            } else {
                recursive.add(line);
            }
        }

        indexMap.put(name, map.size());
        var room = new Room(
                Objects.requireNonNull(name),
                recursive,
                mundane,
                buildGraph(mundane, Objects.requireNonNull(doors))
        );
        map.put(name, room);

        return new Data(map, mundane.size(), indexMap, doors);
    }

    // Builds a graph and then uses bfs to reduce it to a 4 vertex weighted graph,
    // where the weights are the distances between each pair of doors.
    private Graph<Dir, DefaultWeightedEdge> buildGraph(ArrayList<String> mundane, Map<Dir, Vector2i> doors) {
        int n = mundane.size();
        var graph = new SimpleGraph<Vector2i, DefaultWeightedEdge>(DefaultWeightedEdge.class);
        for (var y = 0; y < n; y++) {
            var row = mundane.get(y);
            for (var x = 0; x < n; x++) {
                if (row.charAt(x) == '.') {
                    graph.addVertex(new Vector2i(x, y));
                }
            }
        }
        for (var v1 : graph.vertexSet()) {
            for (var dir : VectorUtil.CARDINAL_DIRS) {
                var w1 = new Vector2i(v1).add(dir);
                try {
                    if (mundane.get(w1.y).charAt(w1.x) == '.') {
                        graph.addEdge(v1, w1);
                    }
                } catch (IndexOutOfBoundsException _) {
                    //
                }
            }
        }
        var bfs = new BFSShortestPath<>(graph);
        var simpleGraph = new SimpleWeightedGraph<Dir, DefaultWeightedEdge>(DefaultWeightedEdge.class);
        for (var v : doors.keySet()) {
            simpleGraph.addVertex(v);
        }
        for (var v : simpleGraph.vertexSet()) {
            for (var w : simpleGraph.vertexSet()) {
                if (v.equals(w)) {
                    continue;
                }
                var path = bfs.getPath(doors.get(v), doors.get(w));
                if (path != null) {
                    var edge = simpleGraph.addEdge(v, w);
                    if (edge != null) {
                        simpleGraph.setEdgeWeight(edge, path.getLength());
                    }
                }
            }
        }
        return simpleGraph;
    }

    @Override
    public Object part1(Data data) {
        long[][][][] mem = new long[10][36][4][4];
        for (var depth = 0; depth < mem.length; depth++) {
            for (var room = 0; room < mem[depth].length; room++) {
                for (var exit = 0; exit < mem[depth][exit].length; exit++) {
                    for (var entry = 0; entry < mem[depth][exit].length; entry++) {
                        mem[depth][room][exit][entry] = UNKNOWN;
                    }
                }
            }
        }
        return distance(9, data.rooms.get('T'), Dir.W, Dir.E, data, mem);
    }

    @Override
    public Object part2(Data data) {
        return null;
    }

    private @Nullable Long distance(int depth, Room room, Dir from, Dir to, Data data, long[][][][] mem) {
        var i = data.indexMap().get(room.name);
        var j = from.ordinal();
        var k = to.ordinal();
        var cached = mem[depth][i][j][k];
        if (cached == NO_PATH) {
            return null;
        }
        if (cached != UNKNOWN) {
            return cached;
        }
        if (depth == 0) {
            var edge = room.graph().getEdge(from, to);
            if (edge != null) {
                var value = (long) room.graph().getEdgeWeight(edge);
                mem[depth][i][j][k] = value;
                return value;
            }
            mem[depth][i][j][k] = NO_PATH;
            return null;
        }
        var pos = new Vector2i(data.doors.get(from));
        var value = dfs(depth, room, pos, from, to, data, mem);
        mem[depth][i][j][k] = value == null ? NO_PATH : value;
        return value;
    }

    private @Nullable Long dfs(int depth, Room room, Vector2i pos, Dir from, Dir to, Data data, long[][][][] mem) {
        var subRooms = data.rooms().get(room.subRoom(pos));
        var best = Long.MAX_VALUE;
        for (var exit : Dir.values()) {
            if (exit == from) {
                continue;
            }
            var dist = distance(depth - 1, subRooms, from, exit, data, mem);
            if (dist == null) {
                continue;
            }
            if (exit == to && pos.equals(data.doors().get(to))) {
                return dist;
            }
            var nextPos = new Vector2i(pos).add(switch (exit) {
                case N -> new Vector2i(0, -1);
                case S -> new Vector2i(0, 1);
                case E -> new Vector2i(1, 0);
                case W -> new Vector2i(-1, 0);
            });
            if (nextPos.x < 0 || nextPos.x >= data.roomSize() || nextPos.y < 0 || nextPos.y >= data.roomSize()) {
                continue;
            }
            var oppositeDoor = switch (exit) {
                case N -> Dir.S;
                case S -> Dir.N;
                case E -> Dir.W;
                case W -> Dir.E;
            };
            var remaining = dfs(depth, room, nextPos, oppositeDoor, to, data, mem);
            if (remaining != null && remaining < best) {
                return dist + 1 + remaining;
            }
        }
        return null;
    }

    private static final String SAMPLE = """
            Room "T":
            
            92tt9
            2929t
            TTt2T
            ttt29
            99t9t
            
            ##.##
            ##..#
            ..#..
            #...#
            ##.##
            
            
            Room "t":
            
            t9tt9
            9t2tt
            t9t9t
            tt22t
            9tt29
            
            ##.##
            ##..#
            ..#..
            #..##
            ##.##
            
            
            Room "9":
            
            92229
            ttt9t
            t2ttt
            t9t29
            9tt9t
            
            ##.##
            ###.#
            ..#..
            #.###
            ##.##
            
            
            Room "2":
            
            92299
            222t2
            222t2
            9t222
            29229
            
            ##.##
            #..##
            ..#..
            ##..#
            ##.##""";
}
