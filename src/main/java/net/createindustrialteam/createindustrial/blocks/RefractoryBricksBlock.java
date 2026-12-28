package net.createindustrialteam.createindustrial.blocks;

import com.mojang.serialization.MapCodec;
import net.createindustrialteam.createindustrial.CIBlocks;
import net.createindustrialteam.createindustrial.multiblock.MachineRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public final class RefractoryBricksBlock extends Block {
    private static final MapCodec<RefractoryBricksBlock> CODEC = simpleCodec(RefractoryBricksBlock::new);

    public RefractoryBricksBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected void onRemove(BlockState oldState, Level level, BlockPos pos, BlockState newState, boolean moving) {
        if (!oldState.is(newState.getBlock()) && !newState.is(CIBlocks.INDUSTRIAL_WINDMILL_BEARING.get())
                && level instanceof ServerLevel server) {
            MachineRegistry.onMemberRemoved(server, pos);
        }
        super.onRemove(oldState, level, pos, newState, moving);
    }
}
