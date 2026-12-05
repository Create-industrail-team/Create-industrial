package net.createindustrialteam.createindustrial.multiblock;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/**
 * Reusable Welder integration for ordinary fixed-pattern multiblocks.
 *
 * A new machine supplies its blueprint, block matchers, controller facing,
 * and persistent assembly state. It does NOT need to edit WelderItem,
 * WelderActions, client outlines, or the controller-finding algorithm.
 *
 * See docs/ADDING_MACHINES.md for the complete registration example.
 * Existing blast furnaces retain their specialized definitions because they
 * support optional hearth bricks, legacy ports and owned molten surfaces.
 */
public abstract class PatternMachineDefinition implements MachineDefinition {
    private final ResourceLocation machineId;
    private final PatternGeometry geometry;
    private final char controllerToken;
    private final Map<Character, Predicate<BlockState>> matchers;

    protected PatternMachineDefinition(ResourceLocation id, VoxelPattern pattern,
            char controllerToken, char airToken,
            Map<Character, Predicate<BlockState>> matchers) {
        this.machineId = Objects.requireNonNull(id, "machine ID");
        this.geometry = new PatternGeometry(Objects.requireNonNull(pattern, "pattern"),
                controllerToken, airToken);
        this.controllerToken = controllerToken;
        this.matchers = Map.copyOf(Objects.requireNonNull(matchers, "matchers"));
        if (geometry.searchRadius() > 12) {
            throw new IllegalArgumentException("Machine exceeds bounded Welder search radius: " + id);
        }
        for (char token : geometry.tokens()) {
            if (token != airToken && !this.matchers.containsKey(token)) {
                throw new IllegalArgumentException("Unmapped pattern token '" + token + "' in " + id);
            }
        }
    }

    @Override public final ResourceLocation id() { return machineId; }
    @Override public final int searchRadius() { return geometry.searchRadius(); }

    /** Read horizontal facing from the controller, normally its FACING blockstate. */
    protected abstract Direction facing(Level level, BlockPos controller);

    private Direction horizontalFacing(Level level, BlockPos controller) {
        Direction facing = Objects.requireNonNull(facing(level, controller), "controller facing");
        if (facing.getAxis() == Direction.Axis.Y) {
            throw new IllegalArgumentException("PatternMachineDefinition requires horizontal facing: " + id());
        }
        return facing;
    }

    @Override public boolean isController(BlockState state) {
        return matchers.get(controllerToken).test(state);
    }

    @Override public Iterable<BlockPos> controllerCandidates(BlockPos member) {
        List<BlockPos> candidates = new ArrayList<>(geometry.controllerOffsets().size());
        for (VoxelPattern.Offset offset : geometry.controllerOffsets()) {
            candidates.add(member.offset(offset.x(), offset.y(), offset.z()));
        }
        return candidates;
    }

    @Override public boolean containsMember(Level level, BlockPos controller, BlockPos member) {
        if (!level.hasChunkAt(controller) || !isController(level.getBlockState(controller))) return false;
        Direction facing = horizontalFacing(level, controller);
        return geometry.contains(facing.getStepX(), facing.getStepZ(),
                member.getX() - controller.getX(), member.getY() - controller.getY(),
                member.getZ() - controller.getZ());
    }

    /** Override for explicitly supported internal fluid/rendering blocks. */
    protected boolean acceptsEmptyCell(Level level, BlockPos controller,
            BlockPos cell, BlockState state) {
        return false;
    }

    @Override public MachineInspection inspect(Level level, BlockPos controller) {
        if (!level.hasChunkAt(controller) || !isController(level.getBlockState(controller))) {
            return new MachineInspection(new AABB(controller), Set.of(), Set.of(), false, false);
        }
        Direction facing = horizontalFacing(level, controller);
        Set<BlockPos> missing = new HashSet<>();
        Set<BlockPos> obstructed = new HashSet<>();
        boolean loaded = true;
        for (PatternGeometry.Cell cell : geometry.cells(facing.getStepX(), facing.getStepZ())) {
            BlockPos at = controller.offset(cell.x(), cell.y(), cell.z());
            if (level.isOutsideBuildHeight(at) || !level.hasChunkAt(at)) {
                loaded = false;
                continue;
            }
            BlockState state = level.getBlockState(at);
            boolean matches = cell.token() == geometry.airToken()
                    ? state.isAir() || acceptsEmptyCell(level, controller, at, state)
                    : matchers.get(cell.token()).test(state);
            if (!matches) {
                (state.isAir() ? missing : obstructed).add(at.immutable());
            }
        }
        return new MachineInspection(outlineBounds(level, controller),
                missing, obstructed, loaded, loaded && missing.isEmpty() && obstructed.isEmpty());
    }

    @Override public boolean matches(Level level, BlockPos controller) {
        return inspect(level, controller).valid();
    }

    @Override public boolean regionLoaded(Level level, BlockPos controller) {
        return inspect(level, controller).loaded();
    }

    @Override public Set<BlockPos> outlineMembers(Level level, BlockPos controller) {
        if (!level.hasChunkAt(controller) || !isController(level.getBlockState(controller))) return Set.of();
        Direction facing = horizontalFacing(level, controller);
        Set<BlockPos> result = new HashSet<>();
        for (PatternGeometry.Cell cell : geometry.cells(facing.getStepX(), facing.getStepZ())) {
            if (cell.token() != geometry.airToken()) {
                result.add(controller.offset(cell.x(), cell.y(), cell.z()).immutable());
            }
        }
        return Set.copyOf(result);
    }

    @Override public AABB outlineBounds(Level level, BlockPos controller) {
        if (!level.hasChunkAt(controller) || !isController(level.getBlockState(controller))) {
            return new AABB(controller);
        }
        Direction facing = horizontalFacing(level, controller);
        PatternGeometry.Extents e = geometry.extents(facing.getStepX(), facing.getStepZ());
        return new AABB(controller.getX() + e.minX(), controller.getY() + e.minY(),
                controller.getZ() + e.minZ(), controller.getX() + e.maxX() + 1,
                controller.getY() + e.maxY() + 1, controller.getZ() + e.maxZ() + 1);
    }
}
