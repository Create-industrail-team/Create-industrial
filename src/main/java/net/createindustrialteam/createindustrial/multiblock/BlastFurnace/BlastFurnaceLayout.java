package net.createindustrialteam.createindustrial.multiblock.BlastFurnace;

import net.createindustrialteam.createindustrial.multiblock.VoxelPattern;

/**
 * Blast Furnace blueprint: 29 fireclay bricks, one hatch, six air spaces.
 * Layer 4 has the four SIDE-MIDDLE bricks (.B./B.B/.B.), not corner towers.
 */
public final class BlastFurnaceLayout {
    public enum Cell { AIR, FIRECLAY, HATCH }

    private static final VoxelPattern PATTERN = VoxelPattern.of(
            new String[] {"BBB", "BBB", "BBB"}, // solid foundation
            new String[] {"BBB", "BBB", "BHB"}, // front-facing hatch, y=1
            new String[] {"BBB", "B.B", "BBB"}, // hollow upper chamber
            new String[] {".B.", "B.B", ".B."} // four raised sides, open center
    );

    private static final java.util.List<VoxelPattern.Offset> CONTROLLER_OFFSETS =
            PATTERN.controllerOffsets('H', '.');

    private BlastFurnaceLayout() {}

    public static java.util.List<VoxelPattern.Offset> controllerOffsets() {
        return CONTROLLER_OFFSETS;
    }

    public static VoxelPattern pattern() { return PATTERN; }

    /** Coordinates relative to the bottom center of the furnace. */
    public static Cell at(int x, int y, int z, int outwardX, int outwardZ) {
        return switch (PATTERN.at(x, y, z, outwardX, outwardZ)) {
            case 'B' -> Cell.FIRECLAY;
            case 'H' -> Cell.HATCH;
            case '.' -> Cell.AIR;
            default -> throw new IllegalStateException("Unknown Blast Furnace pattern token");
        };
    }

    public enum Seen { AIR, FIRECLAY, HATCH, MOLTEN, OTHER, UNLOADED }
    public record Position(int x, int y, int z) {}
    @FunctionalInterface public interface Sampler { Seen get(int x, int y, int z); }
    public record Scan(java.util.List<Position> missing, java.util.List<Position> obstructed,
                       boolean loaded) {
        public boolean valid() { return loaded && missing.isEmpty() && obstructed.isEmpty(); }
    }

    /** The original 29-brick hearth and the 28-brick open core are both supported. */
    public static Scan scan(int outwardX, int outwardZ, boolean assembled, Sampler world) {
        var missing = new java.util.ArrayList<Position>();
        var blocked = new java.util.ArrayList<Position>();
        boolean loaded = true;
        for (int y = 0; y < 4; y++) for (int z = -1; z <= 1; z++) for (int x = -1; x <= 1; x++) {
            Cell expected = at(x, y, z, outwardX, outwardZ);
            Seen actual = world.get(x, y, z);
            if (actual == Seen.UNLOADED) { loaded = false; continue; }
            boolean core = x == 0 && z == 0 && (y == 1 || y == 2);
            if (core && y == 1 && (actual == Seen.AIR || actual == Seen.FIRECLAY)) continue;
            if (core && assembled && actual == Seen.MOLTEN) continue;
            boolean matches = switch (expected) {
                case FIRECLAY -> actual == Seen.FIRECLAY;
                case HATCH -> actual == Seen.HATCH;
                case AIR -> actual == Seen.AIR;
            };
            if (!matches) {
                (actual == Seen.AIR ? missing : blocked).add(new Position(x, y, z));
            }
        }
        return new Scan(java.util.List.copyOf(missing), java.util.List.copyOf(blocked), loaded);
    }
}
