package aoc.puzzles.twentyfive;

import aoc.common.InputUtil;
import aoc.common.PuzzleSolver;

import java.util.Arrays;
import java.util.List;

class D12 extends PuzzleSolver<List<D12.Region>> {

    record Region(int area, List<Integer> presents) {}

    @Override public List<Region> parseInput() {
        return InputUtil
                .getInput25(12)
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
                    return new Region(area, numBoxes);
                })
                .toList();
    }

    @Override public long part1(List<Region> regionList) {
        return regionList.stream().filter(this::presentsFitInRegion).count();
    }

    @Override public long part2(List<Region> regionList) {
        return 0;
    }
    
    private boolean presentsFitInRegion(Region region) {
        return region.presents.stream().reduce(0, Integer::sum) * 8 < region.area;
    }
}
