package net.createindustrialteam.createindustrial.blocks.mechanical_spout;

import com.simibubi.create.AllShapes;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.content.kinetics.base.KineticBlock;
import com.simibubi.create.content.kinetics.simpleRelays.ICogWheel;
import com.simibubi.create.foundation.block.IBE;
import net.createindustrialteam.createindustrial.CIBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import static net.minecraft.world.level.block.state.properties.BlockStateProperties.AXIS;

public class MechanicalSpoutBlock extends KineticBlock implements IBE<MechanicalSpoutBlockEntity>, IWrenchable, ICogWheel {

    public MechanicalSpoutBlock(Properties properties) {
        super(properties);

        // Block needs a blockstate "AXIS" to let it have a large cogwheel, Y Axis is the only blockstate available
        registerDefaultState(stateDefinition.any()
                .setValue(AXIS, Axis.Y));
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return AllShapes.SPOUT;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AXIS);
    }

    @Override
    public boolean isLargeCog() {
        return true;
        //return false;
    }

    @Override
    public Axis getRotationAxis(BlockState state) {
        return Axis.Y;
    }

    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        return false;
    }

    @Override
    public Class<MechanicalSpoutBlockEntity> getBlockEntityClass() {
        return MechanicalSpoutBlockEntity.class;
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType pathComputationType) {
        return false;
    }

    @Override
    public BlockEntityType<? extends MechanicalSpoutBlockEntity> getBlockEntityType() {
        return CIBlockEntities.MECHANICAL_SPOUT_BLOCK.get();
    }
}
