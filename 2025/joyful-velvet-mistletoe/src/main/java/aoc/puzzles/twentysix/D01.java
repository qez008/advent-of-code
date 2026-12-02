package aoc.puzzles.twentysix;

import aoc.common.InputUtil;

import java.util.HashMap;
import java.util.Map;

public class D01 {

    void main() {
        var map = new HashMap<Integer, Integer>();
        InputUtil.getInput(2026, 1).stream().map(Integer::parseInt).forEach(i -> {
            if (map.containsKey(i)) {
                map.put(i, map.get(i) + 1);
            } else {
                map.put(i, 1);
            }
        });
        var ans = map
                .entrySet()
                .stream()
                .sorted(Map.Entry.comparingByValue())
                .limit(3)
                .map(Map.Entry::getKey)
                .reduce(1, (x, y) -> x * y);
        IO.println(ans);
    }
}
