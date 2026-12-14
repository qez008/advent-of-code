package aoc.common;

import org.joml.Vector2i;

import java.util.List;

public class VectorUtil {

    public static final List<Vector2i> CARDINAL_DIRS = List.of(
            new Vector2i(1, 0),
            new Vector2i(-1, 0),
            new Vector2i(0, 1),
            new Vector2i(0, -1)
    );

    private VectorUtil() {}
}
