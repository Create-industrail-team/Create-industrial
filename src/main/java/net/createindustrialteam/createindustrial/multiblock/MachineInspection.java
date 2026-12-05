package net.createindustrialteam.createindustrial.multiblock;

import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;

/** Read-only geometry diagnosis. Renderers may use it; no HUD strings are required. */
public record MachineInspection(AABB bounds, Set<BlockPos> missing, Set<BlockPos> obstructed,
                                boolean loaded, boolean valid) {
    public MachineInspection {
        missing = Set.copyOf(missing);
        obstructed = Set.copyOf(obstructed);
    }
}
