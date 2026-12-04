package aoc.puzzles.twentysix;

import aoc.common.PuzzleSolverV2;

import java.util.List;

public class D04 extends PuzzleSolverV2<List<String>> {

    @Override
    public List<String> parseInput(List<String> input) {
        return input;
    }

    @Override
    public long part1(List<String> barcodes) {
        return barcodes.stream().map(this::findMinInstruction).reduce(Integer::sum).orElseThrow();
    }

    @Override
    public long part2(List<String> barcodes) {
        return findMinInstruction(barcodes.stream().reduce("", String::concat));
    }

    private int findMinInstruction(String barcode) {
        for (var i = 1; i < barcode.length(); i++) {
            var instruction = barcode.substring(0, i).toCharArray();
            if (isMatch(instruction, barcode)) {
                return i;
            }
        }
        return barcode.length();
    }

    private boolean isMatch(char[] instruction, String barcode) {
        for (var i = 0; i < barcode.length(); i++) {
            if (barcode.charAt(i) == '?') {
                continue;
            }
            var j = i % instruction.length;
            if (instruction[j] == '?') {
                instruction[j] = barcode.charAt(i);
                continue;
            }
            if (barcode.charAt(i) != instruction[j]) {
                return false;
            }
        }
        return true;
    }
}
