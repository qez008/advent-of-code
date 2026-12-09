package aoc.puzzles.twentysix;

import aoc.common.PuzzleSolverV2;

import java.util.Arrays;
import java.util.List;

class D08 extends PuzzleSolverV2<D08.Input> {

    // Password offset for part 2
    private static final long OFFSET = 100000000000000L;

    record Input(String seed, int start, int length) {}

    @Override
    public Input parseInput(List<String> input) {
        var test = """
                Seed: abcde
                Password start: 60
                Password length: 8""".split("\n");
        input = Arrays.stream(test).toList();
        var split = input.stream().map(x -> x.split(": ")[1]).toList();
        return new Input(
                split.get(0),
                Integer.parseInt(split.get(1)) - 1,
                Integer.parseInt(split.get(2))
        );
    }

    @Override
    public Object part1(Input input) {
        var targetLength = (input.start + input.length);
        var acc = new StringBuilder(input.seed);

        for (var step = 0; acc.length() < targetLength; step++) {
            var x = new StringBuilder(acc.substring(step, step + step + 1));
            acc.append(x.reverse());
        }
        return acc.substring(input.start, input.start + input.length);
    }

    @Override
    public Object part2(Input input) {
        var str = new StringBuilder();
        for (long i = 0; i < input.length; i++) {
            str.append(charAt(input.seed, input.start + i + OFFSET));
        }
        return str.toString();
    }

    private char charAt(String seed, long index) {
        while (index >= seed.length()) {
            long step = findIteration(index, seed.length());
            long offset = index - iterationStart(step, seed.length());
            index = 2 * step - offset;
        }
        return seed.charAt(Math.toIntExact(index));
    }

    private long iterationStart(long step, long seedLength) {
        return seedLength + step * (step + 1) / 2;
    }

    private long findIteration(long target, long seedLength) {
        long low = 0;
        long high = 20000000L;
        long bestIndex = 0L;

        while(low <= high) {
            long middle = (low + high) / 2;
            var value = iterationStart(middle, seedLength);
            if (value > target) {
                high = middle - 1;
            } else if (value < target) {
                low = middle + 1;
                bestIndex = middle;
            } else {
                return middle;
            }
        }
        return bestIndex;
    }
}
