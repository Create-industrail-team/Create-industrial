package net.createindustrialteam.createindustrial.blocks;

import com.mojang.serialization.MapCodec;
import net.createindustrialteam.createindustrial.multiblock.MachineRegistry;
import net.createindustrialteam.createindustrial.CIBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;

/** DEPRECATED V18 world-save compatibility ID; never placed by a V20 furnace. */
public final class IndustrialPortBlock extends Block {
    public static final MapCodec<IndustrialPortBlock> CODEC = simpleCodec(IndustrialPortBlock::new);
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    public static final EnumProperty<PortMode> MODE = EnumProperty.create("mode", PortMode.class);

    public IndustrialPortBlock(BlockBehaviour.Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(MODE, PortMode.ITEM_IN));
    }
    @Override protected MapCodec<? extends Block> codec() { return CODEC; }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, MODE);
    }
    @Override protected void onRemove(BlockState old, Level level, BlockPos pos, BlockState next, boolean moving) {
        // A Welder clearing the assembly restores the original brick. It must
        // not count as a player mining a machine and recursively disassemble.
        if (!old.is(next.getBlock()) && !next.is(CIBlocks.REFRACTORY_BRICKS.get())
                && level instanceof ServerLevel server)
            MachineRegistry.onMemberRemoved(server, pos);
        super.onRemove(old, level, pos, next, moving);
    }
}
