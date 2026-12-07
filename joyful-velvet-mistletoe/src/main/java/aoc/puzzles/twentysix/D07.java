package aoc.puzzles.twentysix;

import aoc.common.PuzzleSolverV2;
import org.ejml.data.DMatrixRMaj;
import org.ejml.dense.row.CommonOps_DDRM;
import org.joml.Vector2i;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

class D07 extends PuzzleSolverV2<List<D07.Instruction>> {

    sealed interface Instruction {

        String id();

        default List<String> names() {
            return switch (this) {
                case Exact e -> List.of(e.id);
                case Between b -> List.of(b.id, b.a, b.b);
                case Relative r -> List.of(r.id, r.from);
            };
        }

        record Exact(String id, int x, int y) implements Instruction {}

        record Relative(String id, int dx, int dy, String from) implements Instruction {}

        record Between(String id, String a, String b) implements Instruction {}
    }

    @Override
    public List<Instruction> parseInput(List<String> input) {
        var test = """
                A is at 10606,13707
                B is +17,-161 from A
                C is -91,+60 from D
                E is at 10379,13888
                G is +0,-0 from H
                SHOVEL is between F and C
                F is at 9960,13817
                D is between E and B""";
        //        input = Arrays.stream(test.split("\n")).toList();
        return input
                .stream()
                .<Instruction> map(line -> {
                    var split = line.split(" ");
                    if (line.contains("is at")) {
                        var pos = parseCoordinates(split[3]);
                        return new Instruction.Exact(split[0], pos.x, pos.y);
                    }
                    if (line.contains("from")) {
                        var relativePos = parseCoordinates(split[2]);
                        return new Instruction.Relative(split[0], relativePos.x, relativePos.y, split[4]);
                    }
                    if (line.contains("between")) {
                        return new Instruction.Between(split[0], split[3], split[5]);
                    }
                    throw new IllegalArgumentException("Unknown instruction " + line);
                })
                .toList();
    }

    @Override
    public Object part1(List<Instruction> instructions) {
        var shovel = p1Rec("SHOVEL", new HashMap<>(), instructions);
        return "%d,%d".formatted(shovel.x, shovel.y);
    }

    @Override
    public Object part2(List<Instruction> instructions) {
        var mem = new HashMap<String, Vector2i>();
        var nonExactInstructions = new ArrayList<Instruction>();

        for (var instruction : instructions) {
            if (instruction instanceof Instruction.Exact(var id, var x, var y)) {
                mem.put(id, new Vector2i(x, y));
            } else {
                nonExactInstructions.add(instruction);
            }
        }

        var giantX = gaussianElimination(nonExactInstructions, mem);
        return "%d,%d".formatted(giantX.x(), giantX.y());
    }

    private Vector2i parseCoordinates(String coordinates) {
        var split = coordinates.split(",");
        return new Vector2i(Integer.parseInt(split[0]), Integer.parseInt(split[1]));
    }

    private Vector2i p1Rec(String id, HashMap<String, Vector2i> mem, List<Instruction> instructions) {
        if (mem.containsKey(id)) {
            return mem.get(id);
        }
        return instructions
                .stream()
                .filter(x -> x.id().equals(id))
                .map(instruction -> {
                    var pos = switch (instruction) {
                        case Instruction.Exact(var _, var x, var y) -> new Vector2i(x, y);
                        case Instruction.Between(var _, var a, var b) -> {
                            var posA = p1Rec(a, mem, instructions);
                            var posB = p1Rec(b, mem, instructions);
                            var dx = posB.x - posA.x;
                            var dy = posB.y - posA.y;
                            yield new Vector2i(posA.x + dx / 2, posA.y + dy / 2);
                        }
                        case Instruction.Relative(var _, var dx, var dy, var from) -> {
                            var fromPos = p1Rec(from, mem, instructions);
                            yield new Vector2i(fromPos.x + dx, fromPos.y + dy);
                        }
                    };
                    mem.put(instruction.id(), pos);
                    return pos;
                })
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("No element found for id=" + id));
    }

    private Vector2i gaussianElimination(ArrayList<Instruction> instructions, HashMap<String, Vector2i> mem) {
        var unknowns = new ArrayList<String>();
        var col = new HashMap<String, Integer>();
        for (var instruction : instructions) {
            for (var name : instruction.names()) {
                if (!mem.containsKey(name) && !col.containsKey(name)) {
                    col.put(name, unknowns.size());
                    unknowns.add(name);
                }
            }
        }
        var x = mem.get("X");
        if (x != null) {
            return x;
        }
        var columnX = col.get("X");
        if (columnX == null) {
            return null;
        }
        var m = unknowns.size();
        var rowX = build(instructions, mem, col, m, true);
        var rowY = build(instructions, mem, col, m, false);
        eliminate(rowX, m);
        eliminate(rowY, m);
        var vx = read(rowX, columnX, m);
        var vy = read(rowY, columnX, m);
        return vx == null || vy == null ? null : new Vector2i(Math.toIntExact(vx), Math.toIntExact(vy));
    }

    private double[][] build(
            List<Instruction> instructions,
            Map<String, Vector2i> mem,
            Map<String, Integer> col,
            int m,
            boolean xAxis
    ) {
        var rows = new double[instructions.size()][m + 1];
        for (int i = 0; i < instructions.size(); i++) {
            var row = rows[i];
            switch (instructions.get(i)) {
                case Instruction.Relative(var id, int dx, int dy, var from) -> {
                    row[m] = xAxis ? dx : dy;
                    add(row, id, 1, mem, col, m, xAxis);
                    add(row, from, -1, mem, col, m, xAxis);
                }
                case Instruction.Between(var id, var a, var b) -> {
                    add(row, id, 2, mem, col, m, xAxis);
                    add(row, a, -1, mem, col, m, xAxis);
                    add(row, b, -1, mem, col, m, xAxis);
                }
                default -> throw new IllegalStateException();
            }
        }
        return rows;
    }

    private void add(
            double[] row,
            String name,
            double coef,
            Map<String, Vector2i> mem,
            Map<String, Integer> col,
            int m,
            boolean xAxis
    ) {
        var known = mem.get(name);
        if (known != null) {
            row[m] -= coef * (xAxis ? known.x : known.y);
        } else {
            row[col.get(name)] += coef;
        }
    }

    private Long read(double[][] rows, int cx, int m) {
        for (var row : rows) {
            if (Math.abs(row[cx] - 1) > 1e-9) {
                continue;
            }
            boolean alone = true;
            for (int k = 0; k < m; k++) {
                if (k != cx && Math.abs(row[k]) > 1e-9) {
                    alone = false;
                    break;
                }
            }
            if (alone) {
                return Math.round(row[m]);
            }
        }
        return null;
    }

    private void eliminate(double[][] rows, int m) {
        var reduced = CommonOps_DDRM.rref(new DMatrixRMaj(rows), m, null);
        for (int i = 0; i < rows.length; i++) {
            for (int k = 0; k <= m; k++) {
                rows[i][k] = reduced.get(i, k);
            }
        }
    }
}
