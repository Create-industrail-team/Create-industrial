package net.createindustrialteam.createindustrial.multiblock.BlastFurnace;

import net.createindustrialteam.createindustrial.multiblock.VoxelPattern;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Controller search offsets for a structural casing, plus the molten/open
 * chamber cells that players may target to unweld. None loads world chunks.
 */
public final class FurnaceControllerOffsets {
    private static final List<VoxelPattern.Offset> SMALL = create(false);
    private static final List<VoxelPattern.Offset> LARGE = create(true);

    private FurnaceControllerOffsets() {}

    public static List<VoxelPattern.Offset> forScale(boolean large) {
        return large ? LARGE : SMALL;
    }

    private static List<VoxelPattern.Offset> create(boolean large) {
        Set<VoxelPattern.Offset> offsets = new LinkedHashSet<>(large
                ? LargeBlastFurnaceLayout.controllerOffsets()
                : BlastFurnaceLayout.controllerOffsets());
        int frontOffset = large ? 2 : 1;
        int radius = large ? 1 : 0;
        int[] levels = large ? new int[]{1} : new int[]{1, 2};
        for (int[] facing : new int[][]{{0, 1}, {1, 0}, {0, -1}, {-1, 0}}) {
            for (int y : levels) for (int z = -radius; z <= radius; z++)
                for (int x = -radius; x <= radius; x++) {
                    offsets.add(new VoxelPattern.Offset(
                            facing[0] * frontOffset - x, 1 - y,
                            facing[1] * frontOffset - z));
                }
        }
        return List.copyOf(offsets);
    }
}
