package aoc.puzzles.twentysix;

import aoc.common.PuzzleSolverV2;
import org.jgrapht.Graph;
import org.jgrapht.Graphs;
import org.jgrapht.alg.connectivity.ConnectivityInspector;
import org.jgrapht.graph.DefaultEdge;
import org.jgrapht.graph.SimpleGraph;
import org.joml.Vector2i;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

class D09 extends PuzzleSolverV2<D09.Board> {

    private static final List<Character> LEFT_CONNECTIONS = List.of('-', 'L', 'F');
    private static final List<Character> RIGHT_CONNECTIONS = List.of('-', '7', 'J');
    private static final List<Character> UP_CONNECTIONS = List.of('|', '7', 'F');
    private static final List<Character> DOWN_CONNECTIONS = List.of('|', 'L', 'J');

    private static final String SMALL_PRINT_TEST = """
            F-7
            |#|
            L-J""";
    private static final String TEST = """
            ..........
            .|.F..|...
            ..|....-..
            ...L.F-..J
            L...#...-.
            .....-...|
            ..7#L..|..
            |.........
            ..||..-.-.
            ..........""";

    private static final String TEST_PART_2 = """
            F-7#F7
            L.....
            F..JF.
            L..7..
            F.....
            L-J#LJ""";

    @Override
    public Board parseInput(List<String> inp) {
//        var input = Arrays.stream(TEST_PART_2.split("\n")).toList();
                var input = inp;
        var n = input.size();
        var m = input.getFirst().length();
        var board = new Board(n, m, new char[n * m]);
        for (var i = 0; i < board.n; i++) {
            var row = input.get(i);
            for (var j = 0; j < board.m; j++) {
                board.array[index(i, j, board.m)] = row.charAt(j);
            }
        }
        return board;
    }

    @Override
    public Object part1(Board board) {
        var changes = -1;
        while (changes != 0) {
            changes = 0;
            for (var i = 0; i < board.n; i++) {
                for (var j = 0; j < board.m; j++) {
                    changes += fixTrivial(i, j, board) + fixConnection(i, j, board);
                }
            }
        }
        return board.sum();
    }

    @Override
    public Object part2(Board board) {
        var graph = new SimpleGraph<>(DefaultEdge.class);
        for (var i = 0; i < board.n; i++) {
            for (var j = 0; j < board.m; j++) {
                if (board.get(i, j) == '#') {
                    continue;
                }
                graph.addVertex(index(i, j, board.m));
            }
        }
        for (var i = 0; i < board.n; i++) {
            for (var j = 0; j < board.m; j++) {
                switch (board.get(i, j)) {
                    case '-' -> {
                        graph.addEdge(index(i, j, board.m), index(i, j - 1, board.m));
                        graph.addEdge(index(i, j, board.m), index(i, j + 1, board.m));
                    }
                    case '7' -> {
                        graph.addEdge(index(i, j, board.m), index(i, j - 1, board.m));
                        graph.addEdge(index(i, j, board.m), index(i + 1, j, board.m));
                    }
                    case '|' -> {
                        graph.addEdge(index(i, j, board.m), index(i - 1, j, board.m));
                        graph.addEdge(index(i, j, board.m), index(i + 1, j, board.m));
                    }
                    case 'J' -> {
                        graph.addEdge(index(i, j, board.m), index(i - 1, j, board.m));
                        graph.addEdge(index(i, j, board.m), index(i, j - 1, board.m));
                    }
                    case 'L' -> {
                        graph.addEdge(index(i, j, board.m), index(i - 1, j, board.m));
                        graph.addEdge(index(i, j, board.m), index(i, j + 1, board.m));
                    }
                    case 'F' -> {
                        graph.addEdge(index(i, j, board.m), index(i, j + 1, board.m));
                        graph.addEdge(index(i, j, board.m), index(i + 1, j, board.m));
                    }
                }
            }
        }
        completeLoop(graph, board);
        board.fillBoard(graph);
        board.print();
        return board.sum();
    }

    static int index(int i, int j, int m) {
        return i * m + j;
    }

    private int fixTrivial(int i, int j, Board board) {
        if (board.array[index(i, j, board.m)] != '.') {
            return 0;
        }
        var up = Optional
                .of(new Vector2i(j, i - 1))
                .filter(board::inBounds)
                .filter(p -> List.of('7', 'F', '|', '.').contains(board.array[index(p.y, p.x, board.m)]));

        var down = Optional
                .of(new Vector2i(j, i + 1))
                .filter(board::inBounds)
                .filter(p -> List.of('L', 'J', '|', '.').contains(board.array[index(p.y, p.x, board.m)]));

        var left = Optional
                .of(new Vector2i(j - 1, i))
                .filter(board::inBounds)
                .filter(p -> List.of('L', 'F', '-', '.').contains(board.array[index(p.y, p.x, board.m)]));

        var right = Optional
                .of(new Vector2i(j + 1, i))
                .filter(board::inBounds)
                .filter(p -> List.of('7', 'J', '-', '.').contains(board.array[index(p.y, p.x, board.m)]));

        var possibleConnections = Stream
                .of(up, down, left, right)
                .filter(Optional::isPresent)
                .map(Optional::get)
                .toList();

        if (i == 0 && j == 0) {
            IO.println(possibleConnections);
        }

        if (possibleConnections.size() != 2) {
            return 0;
        }
        var a = possibleConnections.getFirst();
        var b = possibleConnections.getLast();
        var dx = b.x - a.x;
        var dy = b.y - a.y;
        char c;
        if (dx == 0) {
            c = '|';
        } else if (dy == 0) {
            c = '-';
        } else if (dx < 0) {
            c = dy < 0 ? '7' : 'J';
        } else {
            c = dy < 0 ? 'F' : 'L';
        }
        board.set(i, j, c);
        return 1;
    }

    private int fixConnection(int i, int j, Board board) {
        if (board.get(i, j) != '.') {
            return 0;
        }
        var left = new Vector2i(j - 1, i);
        var right = new Vector2i(j + 1, i);
        var up = new Vector2i(j, i - 1);
        var down = new Vector2i(j, i + 1);

        if (board.inBounds(left) && LEFT_CONNECTIONS.contains(board.get(left))) {
            if (board.inBounds(right) && RIGHT_CONNECTIONS.contains(board.get(right))) {
                board.set(i, j, '-');
                return 1;
            }
            if (board.inBounds(down) && DOWN_CONNECTIONS.contains(board.get(down))) {
                board.set(i, j, '7');
                return 1;
            }
            if (board.inBounds(up) && UP_CONNECTIONS.contains(board.get(up))) {
                board.set(i, j, 'J');
                return 1;
            }
        }
        if (board.inBounds(down) && DOWN_CONNECTIONS.contains(board.get(down))) {
            if (board.inBounds(up) && UP_CONNECTIONS.contains(board.get(up))) {
                board.set(i, j, '|');
                return 1;
            }
            if (board.inBounds(right) && RIGHT_CONNECTIONS.contains(board.get(right))) {
                board.set(i, j, 'F');
                return 1;
            }
        }
        if (board.inBounds(up) && UP_CONNECTIONS.contains(board.get(up))) {
            if (board.inBounds(right) && RIGHT_CONNECTIONS.contains(board.get(right))) {
                board.set(i, j, 'L');
                return 1;
            }
        }
        return 0;
    }

    private boolean completeLoop(Graph<Object, DefaultEdge> graph, Board board) {
        Object best = null;
        List<Integer> bestOptions = null;

        for (var v : graph.vertexSet()) {
            var required = 2 - graph.degreeOf(v);
            if (required <= 0) continue;

            var options = freeNeighbours((Integer) v, graph, board);
            if (options.isEmpty()) return false;

            if (best == null || options.size() < bestOptions.size()) {
                best = v;
                bestOptions = options;
            }
        }

        if (best == null) {
            return graph.edgeSet().size() == graph.vertexSet().size();
        }

        for (var w : bestOptions) {
            boolean connected = new ConnectivityInspector<>(graph).pathExists(best, w);
            boolean lastEdge = (graph.edgeSet().size() + 1 == graph.vertexSet().size());
            if (connected && !lastEdge) {
                continue;
            }
            graph.addEdge(best, w);
            if (completeLoop(graph, board)) {
                return true;
            }
            graph.removeEdge(best, w);
        }

        return false;
    }

    private List<Integer> freeNeighbours(Integer v, Graph<Object, DefaultEdge> graph, Board board) {
        var i = v / board.m;
        var j = v % board.m;
        return Stream
                .of(new Vector2i(j + 1, i), new Vector2i(j - 1, i), new Vector2i(j, i + 1), new Vector2i(j, i - 1))
                .filter(board::inBounds)
                .filter(p -> board.get(p) != '#')
                .map(pos -> index(pos.y, pos.x, board.m))
                .filter(u -> graph.degreeOf(u) < 2)
                .filter(u -> !graph.containsEdge(u, v))
                .toList();
    }

    record Board(int n, int m, char[] array) {

        void print() {
            for (var i = 0; i < n; i++) {
                var slice = Arrays.copyOfRange(array, index(i, 0, m), index(i + 1, 0, m));
                IO.println(new String(slice));
            }
        }

        char get(int i, int j) {
            return array[index(i, j, m)];
        }

        char get(Vector2i pos) {
            return get(pos.y, pos.x);
        }

        void set(int i, int j, char value) {
            array[index(i, j, m)] = value;
        }

        boolean inBounds(int i, int j) {
            return 0 <= i && i < n && 0 <= j && j < m;
        }

        boolean inBounds(Vector2i pos) {
            return inBounds(pos.y, pos.x);
        }

        public long sum() {
            long sum = 0L;
            for (var i = 0; i < n; i++) {
                for (var j = 0; j < m; j++) {
                    long positionFactor = 1L + i + j * 1000L;
                    sum += positionFactor * switch (array[index(i, j, m)]) {
                        case '|' -> 2;
                        case '-' -> 3;
                        case 'F' -> 5;
                        case '7' -> 7;
                        case 'L' -> 11;
                        case 'J' -> 13;
                        default -> 0;
                    };
                }
            }
            return sum;
        }

        public void fillBoard(Graph<Object, DefaultEdge> graph) {
            for (var o : graph.vertexSet()) {
                int v = (int) o;
                boolean n = false, s = false, w = false, e = false;
                for (Object x : Graphs.neighborListOf(graph, v)) {
                    int u = (int) x;
                    if (u == v - m) n = true;
                    else if (u == v + m) s = true;
                    else if (u == v - 1) w = true;
                    else if (u == v + 1) e = true;
                }
                array[v] = tile(n, s, w, e);
            }
        }

        private static char tile(boolean n, boolean s, boolean w, boolean e) {
            if (n && s) return '|';
            if (w && e) return '-';
            if (s && e) return 'F';
            if (s && w) return '7';
            if (n && w) return 'J';
            if (n && e) return 'L';
            throw new IllegalStateException("Cell does not have exactly 2 connections");
        }
    }
}
