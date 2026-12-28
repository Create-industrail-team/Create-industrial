package net.createindustrialteam.createindustrial.foundry;

import net.createindustrialteam.createindustrial.blocks.BlastFurnaceHatchBlock;
import net.createindustrialteam.createindustrial.blocks.FurnaceScale;
import net.createindustrialteam.createindustrial.CIBlocks;
import net.createindustrialteam.createindustrial.multiblock.BlastFurnace.BlastFurnaceMultiblock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/** Locate the owning formed furnace from any refractory brick without chunk loads.
 * Does not scan the world each tick; uses cached shape-relative controller offsets.
 */
public final class FurnaceConnections {
    private static final BlastFurnaceMultiblock SMALL = new BlastFurnaceMultiblock(FurnaceScale.SMALL);
    private static final BlastFurnaceMultiblock LARGE = new BlastFurnaceMultiblock(FurnaceScale.LARGE);
    private FurnaceConnections() {}

    public static BlastFurnaceBlockEntity resolve(Level level, BlockPos casing) {
        if (!level.hasChunkAt(casing) || !level.getBlockState(casing).is(CIBlocks.REFRACTORY_BRICKS.get())) return null;
        BlastFurnaceBlockEntity match = null;
        for (BlastFurnaceMultiblock machine : new BlastFurnaceMultiblock[]{SMALL, LARGE}) {
            for (BlockPos controllerPos : machine.controllerCandidates(casing)) {
                if (!level.hasChunkAt(controllerPos)) continue;
                BlockState controller = level.getBlockState(controllerPos);
                if (!controller.is(CIBlocks.BLAST_FURNACE_HATCH.get())
                        || !controller.getValue(BlastFurnaceHatchBlock.ASSEMBLED)
                        || controller.getValue(BlastFurnaceHatchBlock.SCALE) != machine.scale()
                        || !machine.containsMember(level, controllerPos, casing)) continue;
                if (!(level.getBlockEntity(controllerPos) instanceof BlastFurnaceBlockEntity candidate)
                        || !candidate.automationAvailable()) continue;
                // Shared casing between two active machines is ambiguous: never leak IO across controllers.
                if (match != null && match != candidate) return null;
                match = candidate;
            }
        }
        return match;
    }
}
