package aoc.common;

import java.util.List;
import java.util.function.Supplier;

public abstract class PuzzleSolverV2<Input> {

    public abstract Input parseInput(List<String> input);

    public abstract Object part1(Input input);

    public abstract Object part2(Input input);

    void main() {
        var year = switch (getClass().getPackageName()) {
            case "aoc.puzzles.twentyfiv" -> 2025;
            case "aoc.puzzles.twentysix" -> 2026;
            default -> throw new IllegalStateException("Unexpected value: " + getClass().getPackageName());
        };
        var day = Integer.parseInt(getClass().getSimpleName().substring(1));

        var data = InputUtil.getInput(year, day);

        var parsedData = measure(() -> parseInput(data), "Parse input");
        var ans1 = measure(() -> part1(parsedData), "Solve part1");
        var ans2 = measure(() -> part2(parsedData), "Solve part2");

        IO.println("p1=" + ans1);
        IO.println("p2=" + ans2);
    }

    private <T> T measure(Supplier<T> operation, String taskName) {
        var start = System.currentTimeMillis();
        var result = operation.get();
        var end = System.currentTimeMillis();
        IO.println("<%s> completed in %dms".formatted(taskName.toUpperCase(), end - start));
        return result;
    }
}
