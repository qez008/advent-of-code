package aoc.puzzles.twentysix;

import aoc.common.PuzzleSolverV2;
import org.jgrapht.Graph;
import org.jgrapht.Graphs;
import org.jgrapht.alg.connectivity.ConnectivityInspector;
import org.jgrapht.graph.DefaultEdge;
import org.jgrapht.graph.SimpleGraph;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.TreeSet;

class D09 extends PuzzleSolverV2<D09.Board> {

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
        int changes;
        do {
            changes = 0;
            for (var i = 0; i < board.n; i++) {
                for (var j = 0; j < board.m; j++) {
                    changes += fix(i, j, board);
                }
            }
        } while (changes != 0);
        return board.sum();
    }

    @Override
    public Object part2(Board board) {
        Graph<Integer, DefaultEdge> graph = new SimpleGraph<>(DefaultEdge.class);
        for (var i = 0; i < board.n; i++) {
            for (var j = 0; j < board.m; j++) {
                if (board.get(i, j) == '#') {
                    continue;
                }
                graph.addVertex(index(i, j, board.m));
            }
        }
        addExistingEdges(graph, board);
        int[] end = new int[board.n * board.m];
        var open = new TreeSet<Integer>();
        for (int v : graph.vertexSet()) {
            if (graph.degreeOf(v) < 2) {
                end[v] = pathEnd(graph, v);
                open.add(v);
            }
        }
        var result = completeLoop(graph, board, end, open);
        if (!result) {
            throw new IllegalStateException("No single loop found");
        }
        board.fillBoard(graph);
        return board.sum();
    }

    private static void addExistingEdges(Graph<Integer, DefaultEdge> graph, Board board) {
        for (var i = 0; i < board.n; i++) {
            for (var j = 0; j < board.m; j++) {
                switch (board.get(i, j)) {
                    case '-' -> {
                        connect(graph, board, i, j, i, j - 1);
                        connect(graph, board, i, j, i, j + 1);
                    }
                    case '7' -> {
                        connect(graph, board, i, j, i, j - 1);
                        connect(graph, board, i, j, i + 1, j);
                    }
                    case '|' -> {
                        connect(graph, board, i, j, i - 1, j);
                        connect(graph, board, i, j, i + 1, j);
                    }
                    case 'J' -> {
                        connect(graph, board, i, j, i - 1, j);
                        connect(graph, board, i, j, i, j - 1);
                    }
                    case 'L' -> {
                        connect(graph, board, i, j, i - 1, j);
                        connect(graph, board, i, j, i, j + 1);
                    }
                    case 'F' -> {
                        connect(graph, board, i, j, i, j + 1);
                        connect(graph, board, i, j, i + 1, j);
                    }
                }
            }
        }
    }

    private static void connect(Graph<Integer, DefaultEdge> graph, Board board, int i, int j, int ni, int nj) {
        if (!board.inBounds(ni, nj) || board.get(ni, nj) == '#') {
            throw new IllegalStateException("Tile at (" + i + ", " + j + ") points off the board or into #");
        }
        graph.addEdge(index(i, j, board.m), index(ni, nj, board.m));
    }

    static int index(int i, int j, int m) {
        return i * m + j;
    }

    private int fix(int i, int j, Board board) {
        if (board.get(i, j) != '.') {
            return 0;
        }
        boolean up = connects(board, i - 1, j, "|7F");
        boolean down = connects(board, i + 1, j, "|LJ");
        boolean left = connects(board, i, j - 1, "-LF");
        boolean right = connects(board, i, j + 1, "-7J");

        if (count(up, down, left, right) != 2) {
            up |= isOpen(board, i - 1, j);
            down |= isOpen(board, i + 1, j);
            left |= isOpen(board, i, j - 1);
            right |= isOpen(board, i, j + 1);
        }
        if (count(up, down, left, right) != 2) {
            return 0;
        }
        board.set(i, j, Board.tile(up, down, left, right));
        return 1;
    }

    private boolean connects(Board board, int i, int j, String tiles) {
        return board.inBounds(i, j) && tiles.indexOf(board.get(i, j)) >= 0;
    }

    private boolean isOpen(Board board, int i, int j) {
        return board.inBounds(i, j) && board.get(i, j) == '.';
    }

    private int count(boolean... values) {
        int c = 0;
        for (boolean v : values) {
            if (v) {
                c++;
            }
        }
        return c;
    }

    private boolean completeLoop(Graph<Integer, DefaultEdge> graph, Board board, int[] end, TreeSet<Integer> open) {
        Integer best = null;
        List<Integer> bestOptions = null;

        for (var v : open) {
            var required = 2 - graph.degreeOf(v);
            var options = freeNeighbours(v, graph, board);
            if (options.size() < required) {
                return false;
            }
            if (best == null || options.size() < bestOptions.size()) {
                best = v;
                bestOptions = options;
                if (options.size() == 1) {
                    break;
                }
            }
        }

        if (best == null) {
            return graph.edgeSet().size() == graph.vertexSet().size()
                    && new ConnectivityInspector<>(graph).isConnected();
        }

        for (var w : bestOptions) {
            // best and w have degree < 2, so they are path ends; same path iff w is best's other end
            boolean closes = end[best] == w;
            boolean lastEdge = graph.edgeSet().size() + 1 == graph.vertexSet().size();
            if (closes && !lastEdge) {
                continue;
            }
            int a = end[best], b = end[w];
            graph.addEdge(best, w);
            end[a] = b;
            end[b] = a;
            if (graph.degreeOf(best) == 2) {
                open.remove(best);
            }
            if (graph.degreeOf(w) == 2) {
                open.remove(w);
            }
            if (completeLoop(graph, board, end, open)) {
                return true;
            }
            graph.removeEdge(best, w);
            end[a] = best;
            end[b] = w;
            open.add(best);
            open.add(w);
        }

        return false;
    }

    private static int pathEnd(Graph<Integer, DefaultEdge> graph, int start) {
        int prev = -1, cur = start;
        while (true) {
            int next = -1;
            for (int u : Graphs.neighborListOf(graph, cur)) {
                if (u != prev) {
                    next = u;
                    break;
                }
            }
            if (next == -1) {
                return cur;
            }
            prev = cur;
            cur = next;
        }
    }

    private List<Integer> freeNeighbours(int v, Graph<Integer, DefaultEdge> graph, Board board) {
        int i = v / board.m, j = v % board.m;
        var result = new ArrayList<Integer>();
        for (int[] d : new int[][]{{0, 1}, {0, -1}, {1, 0}, {-1, 0}}) {
            int ni = i + d[0], nj = j + d[1];
            if (!board.inBounds(ni, nj) || board.get(ni, nj) == '#') {
                continue;
            }
            int u = index(ni, nj, board.m);
            if (graph.degreeOf(u) < 2 && !graph.containsEdge(u, v)) {
                result.add(u);
            }
        }
        return result;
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

        void set(int i, int j, char value) {
            array[index(i, j, m)] = value;
        }

        boolean inBounds(int i, int j) {
            return 0 <= i && i < n && 0 <= j && j < m;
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

        public void fillBoard(Graph<Integer, DefaultEdge> graph) {
            for (int v : graph.vertexSet()) {
                boolean n = false, s = false, w = false, e = false;
                for (int u : Graphs.neighborListOf(graph, v)) {
                    if (u == v - m) {
                        n = true;
                    } else if (u == v + m) {
                        s = true;
                    } else if (u == v - 1) {
                        w = true;
                    } else if (u == v + 1) {
                        e = true;
                    }
                }
                array[v] = tile(n, s, w, e);
            }
        }

        private static char tile(boolean n, boolean s, boolean w, boolean e) {
            if (n && s) {
                return '|';
            }
            if (w && e) {
                return '-';
            }
            if (s && e) {
                return 'F';
            }
            if (s && w) {
                return '7';
            }
            if (n && w) {
                return 'J';
            }
            if (n && e) {
                return 'L';
            }
            throw new IllegalStateException("Cell does not have exactly 2 connections");
        }
    }
}
