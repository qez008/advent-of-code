package aoc.twentyfive.puzzles;

import aoc.twentyfive.common.InputUtil;

import java.util.Arrays;
import java.util.List;

class D12 extends PuzzleSolver<List<D12.Space>> {

    @Override public List<Space> parseInput() {
        return InputUtil
                .getInput(12)
                .stream()
                .filter(line -> line.contains(":") && line.contains("x"))
                .map(line -> {
                    var parts = line.split(": ");
                    var size = parts[0].split("x");
                    var area = Integer.parseInt(size[0]) * Integer.parseInt(size[1]);
                    var numBoxes = Arrays
                            .stream(parts[1].split(" "))
                            .map(Integer::parseInt)
                            .toList();
                    return new Space(area, numBoxes);
                })
                .toList();
    }

    // 553 too low
    // 534 too low
    // 375 too low
    @Override public long part1(List<Space> spaceList) {
        return spaceList.stream().filter(Space::solve).count();
    }

    @Override public long part2(List<Space> spaceList) {
        return 0;
    }
    
    record Space(int area, List<Integer> values) {

        boolean solve() {
            return values.stream().reduce(0, Integer::sum) * 8 < area;
        }
    }
}
