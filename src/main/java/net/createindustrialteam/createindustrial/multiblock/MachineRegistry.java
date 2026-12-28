package net.createindustrialteam.createindustrial.multiblock;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.HashSet;
import java.util.Set;
import net.createindustrialteam.createindustrial.blocks.FurnaceScale;

import net.createindustrialteam.createindustrial.multiblock.BlastFurnace.BlastFurnaceMultiblock;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.AABB;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Welder knows only this registry, never individual machine classes.
 * Each machine keeps its own controller state and recipe/processing extension
 * points; nothing here spawns third-party glue entities or depends on glue logic.
 */
public final class MachineRegistry {
    private static final List<MachineDefinition> DEFINITIONS = new ArrayList<>();

    static {
        register(new BlastFurnaceMultiblock(FurnaceScale.SMALL));
        register(new BlastFurnaceMultiblock(FurnaceScale.LARGE));
    }

    private MachineRegistry() {}

    public static void register(MachineDefinition definition) {
        if (definition.searchRadius() < 1 || definition.searchRadius() > 12) {
            throw new IllegalArgumentException("Machine search radius must be 1..12: " + definition.id());
        }
        if (DEFINITIONS.stream().anyMatch(existing -> existing.id().equals(definition.id()))) {
            throw new IllegalArgumentException("Duplicate machine ID: " + definition.id());
        }
        DEFINITIONS.add(definition);
    }

    public static List<MachineDefinition> definitions() {
        return Collections.unmodifiableList(DEFINITIONS);
    }

    /** Used by the item on the client too; never reads a ServerLevel. */
    public static boolean isController(BlockState state) {
        for (MachineDefinition definition : DEFINITIONS) {
            if (definition.isController(state)) return true;
        }
        return false;
    }

    /** Prevent accidentally beginning a selection on an already-formed hatch. */
    public static boolean isAssembledController(BlockState state) {
        for (MachineDefinition definition : DEFINITIONS) {
            if (definition.isController(state) && definition.isAssembled(state)) return true;
        }
        return false;
    }

    /** Direct one-click assembly on a completed machine's controller (e.g. hatch). */
    public static boolean tryAssembleController(ServerLevel level, BlockPos controller) {
        if (!level.hasChunkAt(controller)) return false;
        BlockState state = level.getBlockState(controller);
        for (MachineDefinition definition : DEFINITIONS) {
            if (!definition.isController(state) || definition.isAssembled(state)) continue;
            if (!definition.regionLoaded(level, controller) || !definition.matches(level, controller)) continue;
            definition.setAssembled(level, controller, true);
            if (!definition.isAssembled(level.getBlockState(controller))) return false;
            definition.onAssembled(level, controller);
            return true;
        }
        return false;
    }

    /**
     * Identify assembled machine members without any server-only calls. Used
     * by the local Welder preview to avoid selecting a finished machine.
     */
    public static boolean isMemberOfAssembled(Level level, BlockPos member) {
        if (!level.hasChunkAt(member)) return false;
        for (MachineDefinition definition : DEFINITIONS) {
            if (findController(level, member, null, definition, true) != null) return true;
        }
        return false;
    }

    /** Pure geometry preview. Does not assemble or alter the world. */
    public static boolean canAssembleAt(Level level, BlockPos member) {
        if (!level.hasChunkAt(member)) return false;
        for (MachineDefinition definition : DEFINITIONS) {
            if (findController(level, member, null, definition, false) != null) return true;
        }
        return false;
    }

    /**
     * One-click server assembly from ANY participating block, not just the
     * hatch. Each definition supplies its own pattern and controller search.
     * Client previews use canAssembleAt, never this mutating method.
     */
    public static boolean tryAssembleAt(ServerLevel level, BlockPos member) {
        if (!level.hasChunkAt(member)) return false;
        for (MachineDefinition definition : DEFINITIONS) {
            BlockPos controller = findController(level, member, null, definition, false);
            if (controller != null && tryAssembleController(level, controller)) return true;
        }
        return false;
    }

    /**
     * The rectangular box is a selection UI, not an invisible glue entity.
     * Controllers anywhere inside the selected box are inspected. Every required
     * block and empty chamber cell is checked by its MachineDefinition.
     */
    public static boolean tryAssembleSelection(ServerLevel level, BlockPos first, BlockPos second) {
        return tryAssembleSelection(level, first, second, null);
    }

    /** Find controllers INSIDE the inclusive box. Both corners may be outside a machine. */
    public static boolean tryAssembleSelection(ServerLevel level, BlockPos first, BlockPos second, ServerPlayer player) {
        if (!net.createindustrialteam.createindustrial.items.WeldSelection.valid(first, second,
                net.createindustrialteam.createindustrial.Config.MAX_WELD_SPAN.get(),
                net.createindustrialteam.createindustrial.Config.MAX_WELD_REACH.get())) return false;
        AABB selected = net.createindustrialteam.createindustrial.items.WeldSelection.bounds(first, second);
        Candidate match = null;
        for (BlockPos mutable : BlockPos.betweenClosed(
                BlockPos.containing(selected.minX, selected.minY, selected.minZ),
                BlockPos.containing(selected.maxX - 1, selected.maxY - 1, selected.maxZ - 1))) {
            if (!level.hasChunkAt(mutable)) continue;
            BlockState state = level.getBlockState(mutable);
            for (MachineDefinition definition : DEFINITIONS) {
                if (!definition.isController(state) || definition.isAssembled(state)) continue;
                AABB machine = definition.outlineBounds(level, mutable);
                if (!encloses(selected, machine) || !definition.regionLoaded(level, mutable)
                        || !definition.matches(level, mutable) || !canEdit(level, player, machine)) continue;
                // Never weld multiple separate machines with a single tool action.
                // The player should select or click the intended controller instead.
                if (match != null && !match.controller().equals(mutable)) return false;
                match = new Candidate(definition, mutable.immutable());
            }
        }
        return match != null && tryAssembleController(level, match.controller());
    }

    public static boolean tryAssembleAt(ServerLevel level, BlockPos member, ServerPlayer player) {
        if (!level.hasChunkAt(member)) return false;
        for (MachineDefinition definition : DEFINITIONS) {
            BlockPos controller = findController(level, member, null, definition, false);
            if (controller == null || !canEdit(level, player, definition.outlineBounds(level, controller))) continue;
            if (tryAssembleController(level, controller)) return true;
        }
        return false;
    }

    public static boolean tryDisassembleAt(ServerLevel level, BlockPos member, ServerPlayer player) {
        boolean changed = false;
        for (MachineDefinition definition : DEFINITIONS) {
            Set<BlockPos> visited = new HashSet<>();
            for (BlockPos candidate : definition.controllerCandidates(member)) {
                if (!visited.add(candidate.immutable()) || !level.hasChunkAt(candidate)) continue;
                BlockState state = level.getBlockState(candidate);
                if (!definition.isController(state) || !definition.isAssembled(state)
                        || !definition.containsMember(level,candidate,member)
                        || !canEdit(level,player,definition.outlineBounds(level,candidate))) continue;
                definition.setAssembled(level,candidate,false);
                if (definition.isAssembled(level.getBlockState(candidate))) continue;
                definition.onDisassembled(level,candidate);
                changed = true;
            }
        }
        return changed;
    }

    private static boolean canEdit(ServerLevel level, ServerPlayer player, AABB bounds) {
        for (BlockPos pos : BlockPos.betweenClosed(BlockPos.containing(bounds.minX,bounds.minY,bounds.minZ),
                BlockPos.containing(bounds.maxX-1,bounds.maxY-1,bounds.maxZ-1))) {
            if (!level.hasChunkAt(pos) || !level.getWorldBorder().isWithinBounds(pos)) return false;
            if (player != null && (!player.mayBuild() || !level.mayInteract(player,pos))) return false;
        }
        return true;
    }
    private static boolean encloses(AABB outer, AABB inner) {
        return outer.minX <= inner.minX && outer.minY <= inner.minY && outer.minZ <= inner.minZ
                && outer.maxX >= inner.maxX && outer.maxY >= inner.maxY && outer.maxZ >= inner.maxZ;
    }

    public record Candidate(MachineDefinition definition, BlockPos controller) {}
    /** Finds the nearest plausible controller even before all its blocks exist. */
    public static Candidate previewAt(Level level, BlockPos member) {
        Candidate best = null;
        int score = Integer.MAX_VALUE;
        for (MachineDefinition definition : DEFINITIONS) {
            for (BlockPos pos : definition.controllerCandidates(member)) {
                if (!level.hasChunkAt(pos) || !definition.isController(level.getBlockState(pos))) continue;
                MachineInspection inspect = definition.inspect(level,pos);
                if (!inspect.bounds().contains(net.minecraft.world.phys.Vec3.atCenterOf(member))) continue;
                int errors = inspect.missing().size() + inspect.obstructed().size() + (inspect.loaded() ? 0 : 1000);
                if (errors < score) { score = errors; best = new Candidate(definition,pos.immutable()); }
            }
        }
        return best;
    }

    /** Shift-right-click clears all assemblies containing this machine member. */
    public static boolean tryDisassembleAt(ServerLevel level, BlockPos member) {
        return disassembleAt(level, member) > 0;
    }

    /** Called before a casing block is removed; preserve every other block. */
    public static void onMemberRemoved(ServerLevel level, BlockPos member) {
        disassembleAt(level, member);
    }

    /**
     * Traverse each unique candidate exactly once. Overlapping valid machines
     * are all released, preventing a mined shared casing from leaving one
     * controller in the assembled state. No chunks are forced to load.
     */
    private static int disassembleAt(ServerLevel level, BlockPos member) {
        int released = 0;
        for (MachineDefinition definition : DEFINITIONS) {
            Set<BlockPos> visited = new HashSet<>();
            for (BlockPos candidate : definition.controllerCandidates(member)) {
                if (!visited.add(candidate.immutable()) || !level.hasChunkAt(candidate)) continue;
                BlockState state = level.getBlockState(candidate);
                if (!definition.isController(state) || !definition.isAssembled(state)
                        || !definition.containsMember(level, candidate, member)) continue;
                definition.setAssembled(level, candidate, false);
                if (definition.isAssembled(level.getBlockState(candidate))) continue;
                definition.onDisassembled(level, candidate);
                released++;
            }
        }
        return released;
    }

    /**
     * Controller tick: validate shape after automation, piston changes, edits,
     * or reload. An unloaded neighbor is not evidence of a broken machine.
     */
    public static boolean verifyController(ServerLevel level, BlockPos controller) {
        BlockState state = level.getBlockState(controller);
        if (state.is(net.createindustrialteam.createindustrial.CIBlocks.BLAST_FURNACE_HATCH.get())
                && state.getValue(net.createindustrialteam.createindustrial.blocks.BlastFurnaceHatchBlock.ASSEMBLED)) {
            // V18 -> V20 safe conversion before the old port positions are validated.
            BlastFurnaceMultiblock.migrateLegacyPorts(level, controller);
        }
        for (MachineDefinition definition : DEFINITIONS) {
            if (!definition.isController(state) || !definition.isAssembled(state)) continue;
            if (!definition.regionLoaded(level, controller)) return true;
            if (definition.matches(level, controller)) return true;
            definition.setAssembled(level, controller, false);
            definition.onDisassembled(level, controller);
            return false;
        }
        return false;
    }

    private static BlockPos findController(Level level, BlockPos first, BlockPos second,
                                           MachineDefinition definition, boolean assembled) {
        Set<BlockPos> visited = new HashSet<>();
        for (BlockPos candidate : definition.controllerCandidates(first)) {
            if (!visited.add(candidate.immutable()) || !level.hasChunkAt(candidate)) continue;
            BlockState state = level.getBlockState(candidate);
            if (!definition.isController(state) || definition.isAssembled(state) != assembled) continue;
            if (!definition.containsMember(level, candidate, first)) continue;
            if (second != null && !definition.containsMember(level, candidate, second)) continue;
            if (!assembled && (!definition.regionLoaded(level, candidate)
                    || !definition.matches(level, candidate))) continue;
            return candidate.immutable();
        }
        return null;
    }
}
