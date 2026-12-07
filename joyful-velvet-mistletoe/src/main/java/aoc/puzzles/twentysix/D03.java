package aoc.puzzles.twentysix;

import aoc.common.PuzzleSolverV2;
import org.joml.Vector2i;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;

public class D03 extends PuzzleSolverV2<Set<Vector2i>> {

    @Override
    public Set<Vector2i> parseInput(List<String> data) {
        var trees = new HashSet<Vector2i>();
        for (var y = 0; y < data.size(); y++) {
            var row = data.get(y);
            for (var x = 0; x < row.length(); x++) {
                if (row.charAt(x) == '#') {
                    var tree = new Vector2i(x, y);
                    trees.add(tree);
                }
            }
        }
        return trees;
    }

    @Override
    public Object part1(Set<Vector2i> trees) {
        return countSquares(trees, dt -> dt.x < 1 || dt.y != 0);
    }

    @Override
    public Object part2(Set<Vector2i> trees) {
        return countSquares(trees, dt -> dt.x < 1 || dt.y < 0);
    }

    private long countSquares(Set<Vector2i> trees, Predicate<Vector2i> predicate) {
        var count = 0;
        for (var a : trees) {
            for (var b : trees) {
                var dt = new Vector2i(b).sub(a);
                if (predicate.test(dt)) {
                    continue;
                }
                var c = new Vector2i(a.x() - dt.y, a.y() + dt.x);
                var d = new Vector2i(b.x() - dt.y, b.y() + dt.x);
                if (!trees.contains(c) || !trees.contains(d)) {
                    continue;
                }
                count++;
            }
        }
        return count;
    }
}
