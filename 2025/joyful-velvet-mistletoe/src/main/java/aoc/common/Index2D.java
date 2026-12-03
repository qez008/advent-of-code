package aoc.common;

import lombok.NonNull;
import org.jetbrains.annotations.NotNull;

public record Index2D(int x, int y) implements Comparable<Index2D>{

    public Index2D up() {
        return new Index2D(x, y - 1);
    }

    public Index2D down() {
        return new Index2D(x, y + 1);
    }

    public Index2D left() {
        return new Index2D(x - 1, y);
    }

    public Index2D right() {
        return new Index2D(x + 1, y);
    }

    public Index2D up(int n) {
        return new Index2D(x, y - n);
    }

    public Index2D down(int n) {
        return new Index2D(x, y + n);
    }

    public Index2D left(int n) {
        return new Index2D(x - n, y);
    }

    public Index2D right(int n) {
        return new Index2D(x + n, y);
    }

    @Override
    public @NonNull String toString() {
        return "(" + x + ", " + y + ")";
    }

    @Override
    public int compareTo(@NotNull Index2D other) {
        var dx = this.x() - other.x();
        var dy = this.y() - other.y();
        if (dx != 0) {
            return dx;
        }
        return dy;
    }
}
