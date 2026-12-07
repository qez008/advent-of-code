package aoc.puzzles.twentysix;

import aoc.common.PuzzleSolverV2;
import org.jgrapht.Graph;
import org.jgrapht.alg.shortestpath.GraphMeasurer;
import org.jgrapht.graph.DefaultEdge;
import org.jgrapht.graph.SimpleGraph;
import org.jgrapht.util.SupplierUtil;

import java.util.*;
import java.util.stream.Stream;

class D06 extends PuzzleSolverV2<Graph<String, DefaultEdge>> {

    @Override
    public Graph<String, DefaultEdge> parseInput(List<String> input) {
        var test = """
                7-8
                6-9,8
                1-4,6
                5-7,6,2
                9-2,4
                3-1
                8-3""";
        //        input = Arrays.stream(test.split("\n")).toList();

        Graph<String, DefaultEdge> grid = new SimpleGraph<>(
                SupplierUtil.createStringSupplier(),
                SupplierUtil.DEFAULT_EDGE_SUPPLIER,
                false
        );
        for (var line : input) {
            var split = Arrays.stream(line.split("-|,")).toList();
            var a = split.getFirst();
            grid.addVertex(a);
            for (var b : split) {
                if (a.equals(b)) {
                    continue;
                }
                if (!grid.containsVertex(b)) {
                    grid.addVertex(b);
                }
                grid.addEdge(a, b);
            }
        }
        return grid;
    }

    @Override
    public Object part1(Graph<String, DefaultEdge> graph) {
        GraphMeasurer<String, DefaultEdge> measurer = new GraphMeasurer<>(graph);
        Set<String> centerNodes = measurer.getGraphCenter();
        return Integer.parseInt(centerNodes.stream().findAny().get());
    }

    @Override
    public Object part2(Graph<String, DefaultEdge> graph) {
        var corners = new ArrayList<String>();
        for (var v : graph.vertexSet()) {
            if (graph.degreeOf(v) == 2) {
                corners.add(v);
            }
        }

        var acc = corners.get(2);
        var col = new ArrayList<String>();
        while (true) {
            col.add(acc);
            final var current = acc;
            acc = graph
                    .edgesOf(current)
                    .stream()
                    .map(edge -> {
                        var source = graph.getEdgeSource(edge);
                        var target = graph.getEdgeTarget(edge);
                        return source.equals(current) ? target : source;
                    })
                    .filter(y -> graph.degreeOf(y) < 4)
                    .filter(y -> !col.contains(y))
                    .findAny()
                    .orElseThrow(() -> {
                        IO.println(col);
                        IO.println(graph.edgesOf(current));
                        throw new IllegalArgumentException();
                    });
            if (corners.contains(acc)) {
                col.add(acc);
                break;
            }
        }

        var targetNode = "2026";

        var seen = new HashSet<>(col);

        var currentCol = col;
        for (var x = 1; x < col.size(); x++) {
            var nextCol = new ArrayList<String>();

            for (var y = 0; y < col.size(); y++) {
                var node = currentCol.get(y);
                var next = graph
                        .edgesOf(node)
                        .stream()
                        .flatMap(edge -> Stream.of(graph.getEdgeTarget(edge), graph.getEdgeSource(edge)))
                        .filter(neighbour -> !neighbour.equals(node))
                        .filter(neighbour -> !seen.contains(neighbour))
                        .findFirst()
                        .orElseThrow();
                /*
                 The light with ID 1 goes at coordinates 47,30.
                 The light with ID 2 goes at coordinates 29,59.
                 The light with ID 3 goes at coordinates 56,35.
                 */
                if (List.of("1", "2", "3", targetNode).contains(next)) {
//                    IO.println("Node: " + next + ": " + (x + 11) + "," + (y + 3));
//                    IO.println("Node " + next + ": " + (x + 0) + "," + (y + 0));
                    IO.println("Node " + next + ": " + (x + 20) + "," + (y + 26));
//                    IO.println("Node " + next + ": " + (x + 34) + "," + (y + 26));
                }
                nextCol.add(next);
            }
            seen.addAll(nextCol);
            currentCol = nextCol;
        }

        return 0;
    }

}
