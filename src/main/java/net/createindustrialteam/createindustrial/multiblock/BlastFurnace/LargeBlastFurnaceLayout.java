package net.createindustrialteam.createindustrial.multiblock.BlastFurnace;

import net.createindustrialteam.createindustrial.multiblock.VoxelPattern;

import java.util.List;

/**
 * Big furnace blueprint, bottom to top, front is SOUTH (+Z), 5x5 and 7 high.
 * B = fireclay; C = existing Blast Furnace Hatch controller; . = required air.
 *
 * IMPORTANT: the supplied first layer lists FOUR 5-wide rows, unlike the five
 * rows on every other layer. To preserve EXACTLY those 20 bricks, the unlisted
 * BACK (north) row is treated as AIR. This choice is isolated here, so it can
 * be changed if the blueprint author clarifies the alignment.
 * No dedicated port blocks: Create funnels and pipes attach to any assembled
 * fireclay casing or to the controller, on any exposed face.
 * Legacy V18 port blocks are converted back to fireclay on first server tick.
 */
public final class LargeBlastFurnaceLayout {
    private static final VoxelPattern PATTERN = VoxelPattern.of(
            new String[]{".....", "BBBBB", "BBBBB", "BBBBB", "BBBBB"},
            new String[]{"BBBBB", "B...B", "B...B", "B...B", "BBCBB"},
            new String[]{".BBB.", "B...B", "B...B", "B...B", ".BBB."},
            new String[]{".BBB.", "B...B", "B...B", "B...B", ".BBB."},
            new String[]{".....", ".BBB.", ".B.B.", ".BBB.", "....."},
            new String[]{".....", "..B..", ".B.B.", "..B..", "....."},
            new String[]{".....", "..B..", ".B.B.", "..B..", "....."}
    );

    private static final List<VoxelPattern.Offset> CONTROLLER_OFFSETS = PATTERN.controllerOffsets('C', '.');
    private LargeBlastFurnaceLayout() {}

    public static VoxelPattern pattern() { return PATTERN; }
    public static List<VoxelPattern.Offset> controllerOffsets() { return CONTROLLER_OFFSETS; }
    public static char at(int x, int y, int z, int frontX, int frontZ) {
        return PATTERN.at(x, y, z, frontX, frontZ);
    }
}
