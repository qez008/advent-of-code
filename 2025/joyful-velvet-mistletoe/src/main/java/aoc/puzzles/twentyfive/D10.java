package aoc.puzzles.twentyfive;

import aoc.common.IlpSolver;
import aoc.common.InputUtil;
import aoc.common.PuzzleSolver;

import java.util.*;
import java.util.regex.MatchResult;
import java.util.regex.Pattern;

class D10 extends PuzzleSolver<List<D10.Machine>> {
 
    record Machine(String indicatorPattern, List<List<Integer>> buttons, List<Integer> joltages) {

        boolean indicatorsMatch(boolean[] indicators) {
            for (var i = 0; i < indicators.length; i++) {
                var expected = indicatorPattern.charAt(i) == '#';
                if (expected != indicators[i]) {
                    return false;
                }
            }
            return true;
        }
    }

    @Override public List<Machine> parseInput() {
        var indicatorRegex = Pattern.compile("\\[([#.]+)\\]");
        var buttonPattern = Pattern.compile("\\(([^)]*)\\)");
        var numberPattern = Pattern.compile("\\d+");
        var joltageRegex = Pattern.compile("\\{(.+?)}");
        return InputUtil
                .getInput25(10)
                .stream()
                .map(line -> {
                    var indicatorMatcher = indicatorRegex.matcher(line);
                    if (!indicatorMatcher.find()) {
                        throw new RuntimeException("indicator pattern not found");
                    }
                    var pattern = indicatorMatcher.group().replace("[", "").replace("]", "");
                    var buttons = buttonPattern
                            .matcher(line)
                            .results()
                            .map(buttonMatch -> numberPattern
                                    .matcher(buttonMatch.group())
                                    .results()
                                    .map(numberMatch -> Integer.parseInt(numberMatch.group()))
                                    .toList())
                            .toList();
                    var joltages = joltageRegex
                            .matcher(line)
                            .results()
                            .flatMap(joltageMatch -> numberPattern
                                    .matcher(joltageMatch.group())
                                    .results()
                                    .map(MatchResult::group)
                                    .map(Integer::parseInt))
                            .toList();
                    return new Machine(pattern, buttons, joltages);
                })
                .toList();
    }

    @Override public long part1(List<Machine> machines) {
        return machines
                .stream()
                .map(this::minButtonPresses)
                .reduce(0L, Long::sum);
    }

    record State(int buttonIndex, boolean[] indicators, int presses) {}

    private long minButtonPresses(Machine machine) {
        var queue = new ArrayDeque<State>();
        queue.add(new State(0, new boolean[machine.indicatorPattern.length()], 0));
        while (!queue.isEmpty()) {
            var next = queue.pop();
            // queue the next button
            if (next.buttonIndex < machine.buttons().size() - 1) {
                queue.addFirst(new State(next.buttonIndex() + 1, next.indicators, next.presses));
            }
            // press this button
            var presses = next.presses + 1;
            var indicators = Arrays.copyOf(next.indicators, next.indicators.length);
            for (var i : machine.buttons.get(next.buttonIndex())) {
                indicators[i] = !indicators[i];
            }
            if (machine.indicatorsMatch(indicators)) {
                return presses;
            }
            queue.addLast(new State(next.buttonIndex, indicators, presses));
        }
        return 0L;
    }

    @Override public long part2(List<Machine> machines) {
        return machines
                .stream()
                .map(this::minButtonPresses2)
                .reduce(0L, Long::sum);
    }

    private long minButtonPresses2(Machine machine) {
        int numCounters = machine.joltages.size();
        int numButtons = machine.buttons.size();
        
        int[][] coefficients = new int[numCounters][numButtons];
        for (int b = 0; b < numButtons; b++) {
            for (int idx : machine.buttons.get(b)) {
                if (idx < numCounters) {
                    coefficients[idx][b] = 1;
                }
            }
        }
        var intarr = new int[machine.joltages.size()];
        for (var i = 0; i < machine.joltages.size(); i++) {
            intarr[i] = machine.joltages.get(i);
        }
        
        return IlpSolver.solveMinSum(coefficients, intarr);
    }
}
