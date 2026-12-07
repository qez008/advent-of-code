package aoc.puzzles.twentysix;

import aoc.common.PuzzleSolverV2;

import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

public class D05 extends PuzzleSolverV2<List<String>> {

    @Override
    public List<String> parseInput(List<String> input) {
//        input = List.of("[9] [*9] [/2] [1->9] [oct] [bksp]");
        return Arrays
                .stream(input.getFirst().split(" "))
                .map(str -> str.replaceAll("\\[|]", ""))
                .toList();
    }

    @Override
    public Object part1(List<String> operations) {
        var numbers = new TreeSet<Integer>();
        p1Rec(0, operations, numbers, 0);
        return numbers.stream().reduce(0, Integer::sum);
    }

    @Override
    public Object part2(List<String> operations) {
        var numbers = new TreeSet<Integer>();
        p2Rec(0, operations, numbers);
        return numbers.stream().reduce(0, Integer::sum);
    }

    private void p1Rec(int acc, List<String> operations, Set<Integer> numbers, int depth) {
        numbers.add(acc);
        if (depth == 3) {
            return;
        }
        for (var op : operations) {
            var next = applyOperation(acc, op);
            p1Rec(next, operations, numbers, depth + 1);
        }
    }

    private void p2Rec(int acc, List<String> operations, TreeSet<Integer> numbers) {
        if (numbers.contains(acc)) {
            return;
        }
        numbers.add(acc);

        for (var op : operations) {
            var next = applyOperation(acc, op);
            if (next > 9999) {
                continue;
            }
            p2Rec(next, operations, numbers);
        }
    }

    int applyOperation(int acc, String op) {
        if (op.contains("->")) {
            var split = op.split("->");
            var str = Integer.toString(acc);
            return Integer.parseInt(str.replace(split[0], split[1]));
        }
        if (op.contains("/")) {
            var div = Integer.parseInt(op.substring(1));
            return acc / div;
        }
        if (op.contains("*")) {
            var mult = Integer.parseInt(op.substring(1));
            return acc * mult;
        }
        if (op.equals("bksp")) {
            var str = Integer.toString(acc);
            if (str.length() == 1) {
                return 0;
            }
            return Integer.parseInt(str.substring(0, str.length() - 1));
        }
        if (op.equals("oct")) {
            var oct = Integer.toOctalString(acc);
            return Integer.parseInt(oct);
        }
        var num = Integer.parseInt(op);
        if (acc == 0) {
            return num;
        }
        var str = Integer.toString(acc) + num;
        return Integer.parseInt(str);
    }
}
