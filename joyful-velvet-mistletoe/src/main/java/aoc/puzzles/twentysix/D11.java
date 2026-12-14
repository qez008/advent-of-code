package aoc.puzzles.twentysix;

import aoc.common.PuzzleSolverV2;
import com.ezylang.evalex.EvaluationException;
import com.ezylang.evalex.Expression;
import com.ezylang.evalex.data.EvaluationValue;
import com.ezylang.evalex.parser.ParseException;

import java.util.*;
import java.util.function.Function;

class D11 extends PuzzleSolverV2<D11.Data> {

    record Data(List<Instruction> instructions, List<Instruction> inverseInstructions) {

        private static final String str = """
                acc = acc + 48 if acc < 460
                acc = 1538 - acc
                acc = 2109 - acc if acc > 1055
                acc = acc + 513
                acc = acc + -8 if acc > 1554
                acc = 3937 - acc
                acc = 4773 - acc if acc > 2385
                acc = acc + 1 if acc > 2380
                acc = 4765 - acc if acc < 2382
                acc = acc + -1 if acc < 2384
                acc = 4769 - acc if acc < 2385
                acc = acc + -359""";

        public static List<Instruction> testInstructions() {
            return Arrays.stream(str.split("\n")).map(Instruction::parse).toList();
        }

        public static List<Instruction> inverseTestInstructions() {
            return Arrays
                    .stream(str.replace(" - ", "  +  ").replace(" + ", "  -  ").replace("  ", " ").split("\n"))
                    .map(Instruction::parse)
                    .toList();
        }

    }

    sealed interface Instruction {

        default long apply(long acc) {
            return switch (this) {
                case Instruction.Unconditional(var op) -> op.apply(acc);
                case Instruction.LessThan(var v, var op) -> acc < v ? op.apply(acc) : acc;
                case Instruction.GreaterThan(var v, var op) -> acc > v ? op.apply(acc) : acc;
            };
        }

        record Unconditional(Function<Long, Long> operation) implements Instruction {}

        record GreaterThan(long value, Function<Long, Long> operation) implements Instruction {}

        record LessThan(long value, Function<Long, Long> operation) implements Instruction {}

        static Instruction parse(String line) {
            var tokens = line.substring("acc = ".length()).split(" if ");
            Expression operation = new Expression(tokens[0]);

            if (tokens.length == 2) {
                var value = Long.parseLong(Arrays.stream(tokens[1].split(" ")).toList().getLast());
                return tokens[1].contains("<")
                        ? new LessThan(value, acc -> eval(operation.with("acc", acc)).getNumberValue().longValue())
                        : new GreaterThan(value, acc -> eval(operation.with("acc", acc)).getNumberValue().longValue());
            }
            return new Instruction.Unconditional(
                    acc -> eval(operation.with("acc", acc)).getNumberValue().longValue()
            );
        }

    }

    private static EvaluationValue eval(Expression exp) {
        try {
            return exp.evaluate();
        } catch (EvaluationException | ParseException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public D11.Data parseInput(List<String> input) {
        var debug = false;
        if (debug) {
            return new Data(Data.testInstructions(), Data.inverseTestInstructions());
        }
        return new Data(
                input.stream().map(Instruction::parse).toList(),
                input.stream().map(x -> x.replace(" - ", "  +  ").replace(
                        " + ",
                        "  -  "
                )).map(Instruction::parse).toList()
        );
    }

    @Override
    public Object part1(D11.Data data) {
        var acc = 2026L;
        for (var instruction : data.instructions()) {
            acc = instruction.apply(acc);
        }
        return acc;
    }

    @Override
    public Object part2(D11.Data data) {
        var ranges = List.of(List.of(2026L, 2026L));

        for (var instruction : data.inverseInstructions().reversed()) {
            var nextRanges = new ArrayList<List<Long>>();
            for (var range : ranges) {
                long lo = range.getFirst();
                long hi = range.getLast();
                switch (instruction) {
                    case Instruction.Unconditional unconditional -> {
                        var x0 = unconditional.apply(lo);
                        var x1 = unconditional.apply(hi);
                        var a = Math.min(x0, x1);
                        var b = Math.max(x0, x1);
                        addRange(a, b, nextRanges);
                    }
                    case Instruction.LessThan(var max, var op) -> {
                        var skipped = Math.max(lo, max);
                        if (skipped <= hi) {
                            addRange(skipped, hi, nextRanges);
                        }
                        var x0 = op.apply(lo);
                        var x1 = op.apply(hi);
                        var a = Math.min(x0, x1);
                        var b = Math.min(Math.max(x0, x1), max - 1);
                        if (a <= b) {
                            addRange(a, b, nextRanges);
                        }
                    }
                    case Instruction.GreaterThan(var min, var op) -> {
                        var skipped = Math.min(hi, min);
                        if (skipped >= lo) {
                            addRange(lo, skipped, nextRanges);
                        }
                        var x0 = op.apply(lo);
                        var x1 = op.apply(hi);
                        var a = Math.max(Math.min(x0, x1), min + 1);
                        var b = Math.max(x0, x1);
                        if (a <= b) {
                            addRange(a, b, nextRanges);
                        }
                    }
                }
            }
            ranges = nextRanges;
            IO.println(ranges.size());
        }
        return ranges.stream().mapToLong(xs -> 1 + xs.getLast() - xs.getFirst()).sum();
    }

    private void addRange(long a, long b, ArrayList<List<Long>> ranges) {
        var index = findIndex(ranges, a);
        if (index == -1) {
            ranges.add(List.of(a, b));
        } else {
            ranges.add(index, List.of(a, b));
        }
        for (var i = 0; i < ranges.size() - 1; i++) {
            var rangeA = ranges.get(i);
            var rangeB = ranges.get(i + 1);
            if ((rangeA.getLast() + 1) >= rangeB.getFirst()) {
                ranges.set(i, List.of(rangeA.getFirst(), Math.max(rangeA.getLast(), rangeB.getLast())));
                ranges.remove(i + 1);
            }
        }
    }

    private int findIndex(List<List<Long>> ranges, long value) {
        for (int i = 0; i < ranges.size(); i++) {
            if (ranges.get(i).getFirst() >= value) {
                return i;
            }
        }
        return -1;
    }
}
