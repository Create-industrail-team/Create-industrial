package net.createindustrialteam.createindustrial.blocks;

import com.mojang.serialization.MapCodec;
import net.createindustrialteam.createindustrial.foundry.BlastFurnaceBlockEntity;
import net.createindustrialteam.createindustrial.foundry.MoltenMetal;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/** A non-colliding visual layer inside an assembled furnace; never an item or world fluid. */
public final class MoltenSurfaceBlock extends Block {
    public static final MapCodec<MoltenSurfaceBlock> CODEC = simpleCodec(MoltenSurfaceBlock::new);
    public static final EnumProperty<MoltenMetal> METAL = EnumProperty.create("metal", MoltenMetal.class,
            metal -> metal != MoltenMetal.NONE);
    public static final IntegerProperty LEVEL = IntegerProperty.create("level", 1, 4);
    public static final BooleanProperty SLAG = BooleanProperty.create("slag");

    public MoltenSurfaceBlock(BlockBehaviour.Properties props) {
        super(props);
        registerDefaultState(stateDefinition.any().setValue(METAL, MoltenMetal.IRON).setValue(LEVEL, 1).setValue(SLAG,false));
    }

    @Override protected MapCodec<? extends Block> codec() { return CODEC; }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(METAL, LEVEL, SLAG);
    }

    /** An orphaned visual must disappear without loading neighboring chunks. */
    @Override protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        boolean waitingForChunk = false;
        for (int depth = 0; depth <= 1; depth++) for (Direction direction : Direction.Plane.HORIZONTAL)
                for(int distance=1;distance<=3;distance++) for(int lateral=-1;lateral<=1;lateral++) {
            BlockPos hatchPos = pos.below(depth).relative(direction,distance).relative(direction.getClockWise(),lateral);
            if (!level.hasChunkAt(hatchPos)) { waitingForChunk = true; continue; }
            if (level.getBlockEntity(hatchPos) instanceof BlastFurnaceBlockEntity furnace
                    && furnace.ownsSurface(pos) && furnace.assembled() && furnace.isMolten()) {
                level.scheduleTick(pos, this, 100);
                return;
            }
        }
        if (waitingForChunk) level.scheduleTick(pos, this, 100);
        else if (level.getBlockState(pos).is(this)) level.removeBlock(pos, false);
    }

    /** Damage comes from the actual stored hot metal, not a decorative glowing texture. */
    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (!(level instanceof ServerLevel server) || (entity instanceof Player player && (player.isSpectator() || player.getAbilities().instabuild))) return;
        if(entity.tickCount%20!=0) return;
        double liquidTop = pos.getY() + (2 + state.getValue(LEVEL) * 3) / 16.0;
        if (entity.getBoundingBox().minY >= liquidTop) return;
        for (int depth = 0; depth <= 1; depth++) for (Direction direction : Direction.Plane.HORIZONTAL)
                for(int distance=1;distance<=3;distance++) for(int lateral=-1;lateral<=1;lateral++) {
            BlockPos hatchPos = pos.below(depth).relative(direction,distance).relative(direction.getClockWise(),lateral);
            if (!server.hasChunkAt(hatchPos)) continue;
            if (!(server.getBlockEntity(hatchPos) instanceof BlastFurnaceBlockEntity furnace)) continue;
            if (!furnace.ownsSurface(pos) || !furnace.dangerouslyHot()) continue;
            if (entity.tickCount % 20 == 0) {
                entity.hurt(server.damageSources().lava(), 4f);
                entity.setRemainingFireTicks(Math.max(80, entity.getRemainingFireTicks()));
            }
            return;
        }
    }
}
