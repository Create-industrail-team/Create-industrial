package net.createindustrialteam.createindustrial.multiblock;

import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.Map;
import java.util.Objects;

/**
 * Declarative, rotated block pattern. Each Y layer is written as rows from
 * north to south. Horizontal coordinates are relative to the center block.
 *
 * Example: layer rows {"BBB", "B.B", "BBB"} describe a hollow 3x3 ring.
 * Tokens are machine-specific: 'B' can mean casing and '.' can mean air.
 * No Minecraft API is required, so patterns can be unit-tested offline.
 */
public final class VoxelPattern {
    private final String[][] layers;
    private final int width;
    private final int depth;
    private final Map<Character, Integer> counts;

    private VoxelPattern(String[][] source) {
        Objects.requireNonNull(source, "layers");
        if (source.length == 0 || source[0] == null || source[0].length == 0) {
            throw new IllegalArgumentException("Pattern must contain at least one layer and row");
        }
        int expectedDepth = source[0].length;
        int expectedWidth = Objects.requireNonNull(source[0][0], "first row").length();
        if (expectedWidth < 1 || (expectedWidth & 1) == 0 || (expectedDepth & 1) == 0) {
            throw new IllegalArgumentException("Pattern footprint must have odd, positive width and depth");
        }
        this.width = expectedWidth;
        this.depth = expectedDepth;
        this.layers = new String[source.length][];
        Map<Character, Integer> countBuilder = new HashMap<>();
        for (int y = 0; y < source.length; y++) {
            String[] rows = Objects.requireNonNull(source[y], "layer " + y);
            if (rows.length != depth) throw new IllegalArgumentException("Wrong depth at layer " + y);
            this.layers[y] = Arrays.copyOf(rows, depth);
            for (int z = 0; z < depth; z++) {
                String row = Objects.requireNonNull(rows[z], "row");
                if (row.length() != width) throw new IllegalArgumentException("Wrong width at layer " + y + ", row " + z);
                for (int x = 0; x < width; x++) {
                    char token = row.charAt(x);
                    if (Character.isWhitespace(token) || Character.isISOControl(token)) {
                        throw new IllegalArgumentException("Invalid machine-pattern token");
                    }
                    countBuilder.merge(token, 1, Integer::sum);
                }
            }
        }
        counts = Map.copyOf(countBuilder);
    }

    /** Each String[] is a Y layer, ordered bottom to top. */
    public static VoxelPattern of(String[]... layers) { return new VoxelPattern(layers); }

    public int width() { return width; }
    public int depth() { return depth; }
    public int height() { return layers.length; }
    public int count(char token) { return counts.getOrDefault(token, 0); }

    public record Offset(int x, int y, int z) {}

    /**
     * All relative controller locations possible for an occupied member,
     * across all four rotations. This is calculated entirely from the shape,
     * once, without touching the game world or loading any chunks.
     * Exactly one controller token is required per pattern.
     */
    public List<Offset> controllerOffsets(char controllerToken, char airToken) {
        if (controllerToken == airToken || count(controllerToken) != 1) {
            throw new IllegalArgumentException("Expected exactly one non-air controller");
        }
        Set<Offset> results = new LinkedHashSet<>();
        int[][] directions = {{0, 1}, {1, 0}, {0, -1}, {-1, 0}};
        for (int[] facing : directions) {
            int fx = facing[0], fz = facing[1];
            Offset controller = null;
            for (int y = 0; y < height(); y++) {
                for (int z = -depth / 2; z <= depth / 2; z++) {
                    for (int x = -width / 2; x <= width / 2; x++) {
                        if (layers[y][z + depth / 2].charAt(x + width / 2) != controllerToken) continue;
                        controller = new Offset(fz * x + fx * z, y, -fx * x + fz * z);
                    }
                }
            }
            if (controller == null) throw new IllegalStateException("Controller not found");
            for (int y = 0; y < height(); y++) {
                for (int z = -depth / 2; z <= depth / 2; z++) {
                    for (int x = -width / 2; x <= width / 2; x++) {
                        if (layers[y][z + depth / 2].charAt(x + width / 2) == airToken) continue;
                        int wx = fz * x + fx * z;
                        int wz = -fx * x + fz * z;
                        results.add(new Offset(controller.x - wx, controller.y - y, controller.z - wz));
                    }
                }
            }
        }
        return List.copyOf(results);
    }

    /**
     * World-offset lookup for a machine whose local front is SOUTH (+Z).
     * Rotation supports NORTH/SOUTH/EAST/WEST through the outward unit vector.
     */
    public char at(int x, int y, int z, int outwardX, int outwardZ) {
        if (Math.abs(outwardX) + Math.abs(outwardZ) != 1) {
            throw new IllegalArgumentException("Outward direction must be cardinal");
        }
        int localX = outwardZ * x - outwardX * z;
        int localZ = outwardX * x + outwardZ * z;
        int gridX = localX + width / 2;
        int gridZ = localZ + depth / 2;
        if (y < 0 || y >= height() || gridX < 0 || gridX >= width || gridZ < 0 || gridZ >= depth) {
            throw new IllegalArgumentException("Position outside machine pattern");
        }
        return layers[y][gridZ].charAt(gridX);
    }
}
