package net.createindustrialteam.createindustrial.multiblock;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import java.util.Set;
import net.minecraft.world.level.block.state.BlockState;

/**
 * One machine family, independent of Create's moving-contraption glue.
 *
 * To add a new machine, implement this interface and register its instance in
 * MachineRegistry. The Welder, selection preview and disassembly tool need no
 * changes for additional machines.
 */
public interface MachineDefinition {
    ResourceLocation id();

    /** Maximum distance, in blocks, from a machine part to its controller. */
    int searchRadius();

    /**
     * Candidate controllers for a member. The default is a bounded scan that
     * works for any future machine. Machine definitions with known geometry
     * should override this to avoid unnecessary world/block-state reads.
     */
    default Iterable<BlockPos> controllerCandidates(BlockPos member) {
        int radius = searchRadius();
        return BlockPos.betweenClosed(member.offset(-radius, -radius, -radius),
                member.offset(radius, radius, radius));
    }

    /** Quick filter while scanning nearby controller positions. */
    boolean isController(BlockState state);

    /** Geometry check; must include the controller itself. */
    boolean containsMember(Level level, BlockPos controller, BlockPos member);

    /** Verify every required block, its orientation and all required empty cells. */
    boolean matches(Level level, BlockPos controller);

    /** False for an incomplete chunk neighborhood; never force-load terrain. */
    default boolean regionLoaded(Level level, BlockPos controller) { return true; }

    /**
     * Geometry for client-only, non-interactive outlines when a Welder is held.
     * Override to draw the actual assembled machine; defaults keep new machine
     * definitions backwards-compatible until artwork is available.
     */
    default Set<BlockPos> outlineMembers(Level level, BlockPos controller) {
        return Set.of(controller.immutable());
    }

    /** Inclusive machine extent. Never return a client-only renderer object. */
    default AABB outlineBounds(Level level, BlockPos controller) {
        return new AABB(controller);
    }

    /** Visual validation data for an unformed machine. */
    default MachineInspection inspect(Level level, BlockPos controller) {
        return new MachineInspection(outlineBounds(level, controller), Set.of(), Set.of(),
                regionLoaded(level, controller), matches(level, controller));
    }

    /** Persistent machine state, normally a blockstate or controller block entity. */
    boolean isAssembled(BlockState controllerState);

    /** Change the persisted state without replacing surrounding player blocks. */
    void setAssembled(ServerLevel level, BlockPos controller, boolean assembled);

    /** Future machine types may initialize inventories/timers here. */
    default void onAssembled(ServerLevel level, BlockPos controller) {}

    /** Future machine types may stop processing or release resources here. */
    default void onDisassembled(ServerLevel level, BlockPos controller) {}
}
