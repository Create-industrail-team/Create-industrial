package net.createindustrialteam.createindustrial.multiblock.BlastFurnace;

import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.createindustrialteam.createindustrial.CreateIndustrial;
import net.createindustrialteam.createindustrial.blocks.BlastFurnaceHatchBlock;
import net.createindustrialteam.createindustrial.blocks.FurnaceScale;
import net.createindustrialteam.createindustrial.blocks.IndustrialPortBlock;
import net.createindustrialteam.createindustrial.CIBlocks;
import net.createindustrialteam.createindustrial.blocks.PortMode;
import net.createindustrialteam.createindustrial.foundry.BlastFurnaceBlockEntity;
import net.createindustrialteam.createindustrial.multiblock.MachineDefinition;
import net.createindustrialteam.createindustrial.multiblock.MachineInspection;
import net.createindustrialteam.createindustrial.multiblock.VoxelPattern;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/**
 * Independent small (3x3x4) and large (5x5x7) foundry patterns. Both use the
 * same hatch, Welder, storage implementation and recipe engine. No glue data.
 */
public final class BlastFurnaceMultiblock implements MachineDefinition {
    private final FurnaceScale scale;
    private final ResourceLocation id;

    public BlastFurnaceMultiblock() { this(FurnaceScale.SMALL); }
    public BlastFurnaceMultiblock(FurnaceScale scale) {
        this.scale = scale;
        this.id = ResourceLocation.fromNamespaceAndPath(CreateIndustrial.MODID,
                scale == FurnaceScale.SMALL ? "blast_furnace" : "large_blast_furnace");
    }
    public FurnaceScale scale() { return scale; }
    @Override public ResourceLocation id() { return id; }
    @Override public int searchRadius() { return scale == FurnaceScale.LARGE ? 8 : 4; }
    @Override public boolean isController(BlockState state) {
        return state.is(CIBlocks.BLAST_FURNACE_HATCH.get());
    }
    @Override public boolean isAssembled(BlockState state) {
        return isController(state) && state.getValue(BlastFurnaceHatchBlock.ASSEMBLED)
                && state.getValue(BlastFurnaceHatchBlock.SCALE) == scale;
    }
    /** No eager allocation of dozens of BlockPos objects on every Create pipe tick. */
    @Override public Iterable<BlockPos> controllerCandidates(BlockPos member) {
        List<VoxelPattern.Offset> offsets = FurnaceControllerOffsets.forScale(scale == FurnaceScale.LARGE);
        return () -> new java.util.Iterator<>() {
            private int index;
            @Override public boolean hasNext() { return index < offsets.size(); }
            @Override public BlockPos next() {
                if (!hasNext()) throw new java.util.NoSuchElementException();
                VoxelPattern.Offset offset = offsets.get(index++);
                return member.offset(offset.x(),offset.y(),offset.z());
            }
        };
    }

    private BlockPos center(BlockPos hatch, Direction facing) {
        return hatch.below().relative(facing.getOpposite(), scale.frontOffset());
    }

    /** Historical V18 positions, for converting saves; never generates new port blocks. */
    public static Map<PortMode, BlockPos> legacyPortPositions(BlockPos hatch, Direction facing, FurnaceScale size) {
        EnumMap<PortMode, BlockPos> result = new EnumMap<>(PortMode.class);
        BlockPos center = hatch.relative(facing.getOpposite(), size.frontOffset());
        Direction left = facing.getClockWise();
        Direction right = facing.getCounterClockWise();
        int radius = size.width() / 2;
        if (size == FurnaceScale.LARGE) {
            BlockPos items = center.relative(facing.getOpposite());
            BlockPos fluids = center.relative(facing);
            result.put(PortMode.ITEM_IN, items.relative(left, radius));
            result.put(PortMode.ITEM_OUT, items.relative(right, radius));
            result.put(PortMode.FLUID_IN, fluids.relative(left, radius));
            result.put(PortMode.FLUID_OUT, fluids.relative(right, radius));
        } else {
            result.put(PortMode.ITEM_IN, center.relative(left, radius));
            result.put(PortMode.FLUID_OUT, center.relative(right, radius).above());
        }
        return Map.copyOf(result);
    }

    /** Convert placed legacy port blocks to ordinary fireclay with no inventory loss.
     * Called on the server before validation and after assembly-state changes.
     * All targeted positions are known to be part of this assembled furnace.
     */
    public static void migrateLegacyPorts(ServerLevel level, BlockPos hatch) {
        BlockState controller = level.getBlockState(hatch);
        if (!controller.is(CIBlocks.BLAST_FURNACE_HATCH.get())
                || !controller.getValue(BlastFurnaceHatchBlock.ASSEMBLED)) return;
        FurnaceScale scale = controller.getValue(BlastFurnaceHatchBlock.SCALE);
        Direction front = controller.getValue(BlastFurnaceHatchBlock.FACING);
        for (var entry : legacyPortPositions(hatch, front, scale).entrySet()) {
            BlockPos pos = entry.getValue();
            if (!level.hasChunkAt(pos)) continue;
            BlockState old = level.getBlockState(pos);

            if (old.is(CIBlocks.INDUSTRIAL_PORT.get())
                    && old.getValue(IndustrialPortBlock.MODE) == entry.getKey()) {
                level.setBlock(pos, CIBlocks.REFRACTORY_BRICKS.get().defaultBlockState(), 3);
                level.invalidateCapabilities(pos);
            }
        }
    }

    /** Invalidate cached Create handlers when the casing gains or loses a machine. */
    private void invalidateMemberCapabilities(ServerLevel level, BlockPos hatch, Direction facing) {
        BlockPos base = center(hatch, facing);
        int radius = scale.width() / 2;
        for (int y = 0; y < scale.height(); y++) for (int z = -radius; z <= radius; z++)
            for (int x = -radius; x <= radius; x++) {
                if (expected(x, y, z, facing) == '.') continue;
                BlockPos member = base.offset(x, y, z);
                if (level.hasChunkAt(member)) level.invalidateCapabilities(member);
            }
    }

    private record Scan(Set<BlockPos> missing, Set<BlockPos> blocked, boolean loaded) {
        boolean valid() { return loaded && missing.isEmpty() && blocked.isEmpty(); }
        int score() { return missing.size() + blocked.size() + (loaded ? 0 : 1000); }
    }
    private char expected(int x, int y, int z, Direction facing) {
        if (scale == FurnaceScale.LARGE)
            return LargeBlastFurnaceLayout.at(x, y, z, facing.getStepX(), facing.getStepZ());
        return switch (BlastFurnaceLayout.at(x, y, z, facing.getStepX(), facing.getStepZ())) {
            case AIR -> '.';
            case FIRECLAY -> 'B';
            case HATCH -> 'C';
        };
    }
    private Scan scan(Level level, BlockPos hatch, Direction front) {
        BlockPos base = center(hatch, front);
        boolean formed = isAssembled(level.getBlockState(hatch));
        BlastFurnaceBlockEntity owner = level.getBlockEntity(hatch) instanceof BlastFurnaceBlockEntity be
                ? be : null;
        Set<BlockPos> missing = new HashSet<>(), blocked = new HashSet<>();
        boolean loaded = true;
        int radius = scale.width() / 2;
        for (int y = 0; y < scale.height(); y++) {
            for (int z = -radius; z <= radius; z++) {
                for (int x = -radius; x <= radius; x++) {
                    BlockPos at = base.offset(x, y, z);
                    if (level.isOutsideBuildHeight(at) || !level.hasChunkAt(at)) { loaded = false; continue; }
                    char required = expected(x, y, z, front);
                    BlockState state = level.getBlockState(at);
                    // The live matcher must agree with the offline blueprints:
                    // open lower hearths and this furnace's own molten surface
                    // must never invalidate a working multiblock.
                    FurnaceCellMatcher.Material material;
                    if (state.isAir()) material = FurnaceCellMatcher.Material.AIR;
                    else if (state.is(CIBlocks.REFRACTORY_BRICKS.get()))
                        material = FurnaceCellMatcher.Material.FIRECLAY;
                    else if (state.is(CIBlocks.BLAST_FURNACE_HATCH.get()))
                        material = FurnaceCellMatcher.Material.HATCH;
                    else if (state.is(CIBlocks.MOLTEN_SURFACE.get()) && formed && owner != null
                            && owner.ownsSurface(at))
                        material = FurnaceCellMatcher.Material.OWNED_MOLTEN;
                    else material = FurnaceCellMatcher.Material.OTHER;
                    if (!FurnaceCellMatcher.matches(scale == FurnaceScale.LARGE,
                            x, y, z, required, formed, material)) {
                        (state.isAir() ? missing : blocked).add(at.immutable());
                    }
                }
            }
        }
        return new Scan(Set.copyOf(missing), Set.copyOf(blocked), loaded);
    }
    private Direction facing(Level level, BlockPos hatch) {
        BlockState state = level.getBlockState(hatch);
        if (!isController(state)) return Direction.NORTH;
        Direction best = state.getValue(BlastFurnaceHatchBlock.FACING);
        if (state.getValue(BlastFurnaceHatchBlock.ASSEMBLED)) return best;
        int bestScore = scan(level, hatch, best).score();
        for (Direction candidate : Direction.Plane.HORIZONTAL) {
            if (candidate == best || bestScore == 0) continue;
            int score = scan(level, hatch, candidate).score();
            if (score < bestScore) { bestScore = score; best = candidate; }
        }
        return best;
    }
    private AABB bounds(BlockPos base) {
        int radius = scale.width() / 2;
        return new AABB(base.getX() - radius, base.getY(), base.getZ() - radius,
                base.getX() + radius + 1, base.getY() + scale.height(), base.getZ() + radius + 1);
    }
    @Override public MachineInspection inspect(Level level, BlockPos hatch) {
        if (!isController(level.getBlockState(hatch)))
            return new MachineInspection(new AABB(hatch), Set.of(), Set.of(), false, false);
        if (level.getBlockState(hatch).getValue(BlastFurnaceHatchBlock.ASSEMBLED)
                && !isAssembled(level.getBlockState(hatch)))
            return new MachineInspection(new AABB(hatch), Set.of(), Set.of(), false, false);
        Direction front = facing(level, hatch);
        Scan seen = scan(level, hatch, front);
        return new MachineInspection(bounds(center(hatch, front)), seen.missing(),
                seen.blocked(), seen.loaded(), seen.valid());
    }
    @Override public boolean regionLoaded(Level level, BlockPos hatch) { return inspect(level, hatch).loaded(); }
    @Override public boolean matches(Level level, BlockPos hatch) { return inspect(level, hatch).valid(); }
    @Override public boolean containsMember(Level level, BlockPos hatch, BlockPos member) {
        if (!isController(level.getBlockState(hatch))) return false;
        if (level.getBlockState(hatch).getValue(BlastFurnaceHatchBlock.ASSEMBLED)
                && !isAssembled(level.getBlockState(hatch))) return false;
        Direction front = facing(level, hatch);
        BlockPos base = center(hatch, front);
        int x = member.getX() - base.getX(), y = member.getY() - base.getY(), z = member.getZ() - base.getZ();
        int radius = scale.width() / 2;
        if (Math.abs(x) > radius || Math.abs(z) > radius || y < 0 || y >= scale.height()) return false;
        if (level.getBlockState(member).is(CIBlocks.MOLTEN_SURFACE.get())
                && level.getBlockEntity(hatch) instanceof BlastFurnaceBlockEntity furnace
                && furnace.assembled() && furnace.ownsSurface(member)
                && FurnaceCellMatcher.isChamberCell(scale == FurnaceScale.LARGE, x, y, z)) return true;
        // An ALT-selected empty inner chamber may also be used to remove a
        // completed weld, but it cannot count as a structural assembly member.
        if (level.getBlockState(member).isAir() && isAssembled(level.getBlockState(hatch))
                && FurnaceCellMatcher.isChamberCell(scale == FurnaceScale.LARGE, x, y, z)) return true;
        if (scale == FurnaceScale.SMALL && x == 0 && y == 1 && z == 0
                && !level.getBlockState(member).is(CIBlocks.REFRACTORY_BRICKS.get())) return false;
        return expected(x,y,z,front) != '.';
    }
    @Override public Set<BlockPos> outlineMembers(Level level, BlockPos hatch) {
        Direction front = facing(level, hatch);
        BlockPos base = center(hatch, front);
        Set<BlockPos> members = new HashSet<>();
        int radius = scale.width() / 2;
        for (int y = 0; y < scale.height(); y++) for (int z = -radius; z <= radius; z++)
            for (int x = -radius; x <= radius; x++) {
                if (expected(x,y,z,front) == '.') continue;
                BlockPos pos = base.offset(x,y,z);
                if (scale == FurnaceScale.SMALL && x == 0 && z == 0 && y == 1
                        && !level.getBlockState(pos).is(CIBlocks.REFRACTORY_BRICKS.get())) continue;
                members.add(pos.immutable());
            }
        return Set.copyOf(members);
    }
    @Override public AABB outlineBounds(Level level, BlockPos hatch) {
        return bounds(center(hatch, facing(level,hatch)));
    }
    @Override public void setAssembled(ServerLevel level, BlockPos hatch, boolean assembled) {
        BlockState current = level.getBlockState(hatch);
        if (!isController(current)) return;
        if (assembled) {
            if (current.getValue(BlastFurnaceHatchBlock.ASSEMBLED)) return;
            if(level.getBlockEntity(hatch) instanceof BlastFurnaceBlockEntity stored) {
                int capacity=net.createindustrialteam.createindustrial.foundry.FurnaceRules.capacity(scale==FurnaceScale.LARGE);
                if(stored.amount()>capacity || stored.slagAmount()>capacity) return;
            }
            Direction front = facing(level, hatch);
            if (!scan(level, hatch, front).valid()) return;
            current = current.setValue(BlastFurnaceHatchBlock.FACING, front)
                    .setValue(BlastFurnaceHatchBlock.SCALE, scale);
        } else if (!isAssembled(current)) return;
        Direction front = current.getValue(BlastFurnaceHatchBlock.FACING);
        if (!assembled) migrateLegacyPorts(level, hatch);
        level.setBlock(hatch, current.setValue(BlastFurnaceHatchBlock.ASSEMBLED,assembled)
                .setValue(BlastFurnaceHatchBlock.LIT,false), 3);
        // Cached external handlers must be invalidated at each lifecycle change.
        invalidateMemberCapabilities(level, hatch, front);
        if (assembled) level.scheduleTick(hatch,CIBlocks.BLAST_FURNACE_HATCH.get(),20);
    }
    /** Old ports must not be stranded as invalid blocks when their hatch is mined. */
    public static void restorePortsOnControllerBreak(ServerLevel level, BlockPos hatch, BlockState oldState) {
        if (!oldState.is(CIBlocks.BLAST_FURNACE_HATCH.get())
                || !oldState.getValue(BlastFurnaceHatchBlock.ASSEMBLED)) return;
        FurnaceScale size = oldState.getValue(BlastFurnaceHatchBlock.SCALE);
        for (var entry : legacyPortPositions(hatch, oldState.getValue(BlastFurnaceHatchBlock.FACING), size).entrySet()) {
            BlockPos at = entry.getValue();
            if (level.hasChunkAt(at) && level.getBlockState(at).is(CIBlocks.INDUSTRIAL_PORT.get())) {
                BlockState old = level.getBlockState(at);
                if (old.getValue(IndustrialPortBlock.MODE) == entry.getKey()) {
                    level.setBlock(at, CIBlocks.REFRACTORY_BRICKS.get().defaultBlockState(), 3);
                    level.invalidateCapabilities(at);
                }
            }
        }
    }
    @Override public void onAssembled(ServerLevel level, BlockPos hatch) {
        if (level.getBlockEntity(hatch) instanceof BlastFurnaceBlockEntity be) be.assemblyChanged(level);
    }
    @Override public void onDisassembled(ServerLevel level, BlockPos hatch) {
        if (level.getBlockEntity(hatch) instanceof BlastFurnaceBlockEntity be) be.assemblyChanged(level);
    }
}
