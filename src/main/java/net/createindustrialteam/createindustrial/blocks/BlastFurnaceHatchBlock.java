package net.createindustrialteam.createindustrial.blocks;

import com.mojang.serialization.MapCodec;
import net.createindustrialteam.createindustrial.foundry.BlastFurnaceBlockEntity;
import net.createindustrialteam.createindustrial.foundry.FurnaceRecipes;
import net.createindustrialteam.createindustrial.multiblock.BlastFurnace.BlastFurnaceMultiblock;
import net.createindustrialteam.createindustrial.CIBlockEntities;
import net.createindustrialteam.createindustrial.multiblock.MachineRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Containers;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

/** Refractory controller for both foundry sizes; no inventory GUI. */
public final class BlastFurnaceHatchBlock extends BaseEntityBlock implements com.simibubi.create.content.equipment.wrench.IWrenchable {
    public static final MapCodec<BlastFurnaceHatchBlock> CODEC = simpleCodec(BlastFurnaceHatchBlock::new);
    public static final BooleanProperty ASSEMBLED = BooleanProperty.create("assembled");
    public static final BooleanProperty LIT = BooleanProperty.create("lit");
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    public static final EnumProperty<FurnaceScale> SCALE = EnumProperty.create("scale", FurnaceScale.class);

    public BlastFurnaceHatchBlock(BlockBehaviour.Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(ASSEMBLED, false).setValue(LIT, false).setValue(SCALE, FurnaceScale.SMALL));
    }

    @Override protected MapCodec<? extends BaseEntityBlock> codec() { return CODEC; }
    @Override protected RenderShape getRenderShape(BlockState state) { return RenderShape.MODEL; }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<net.minecraft.world.level.block.Block, BlockState> builder) {
        builder.add(FACING, ASSEMBLED, LIT, SCALE);
    }
    @Override public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }
    @Override protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }
    @Override protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }
    @Override public InteractionResult onWrenched(BlockState state, net.minecraft.world.item.context.UseOnContext context) {
        // A live controller cannot be rotated away from its tank and structure.
        if (state.getValue(ASSEMBLED)) return InteractionResult.SUCCESS;
        if (!context.getLevel().isClientSide()) {
            context.getLevel().setBlock(context.getClickedPos(), state.setValue(FACING,
                    state.getValue(FACING).getClockWise()), 3);
            com.simibubi.create.content.equipment.wrench.IWrenchable.playRotateSound(
                    context.getLevel(), context.getClickedPos());
        }
        return InteractionResult.SUCCESS;
    }
    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new BlastFurnaceBlockEntity(pos, state);
    }
    @Override @Nullable
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide() ? null : createTickerHelper(type, CIBlockEntities.BLAST_FURNACE.get(), BlastFurnaceBlockEntity::tick);
    }
    @Override protected ItemInteractionResult useItemOn(ItemStack held, BlockState state, Level level,
                BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!state.getValue(ASSEMBLED)) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;

        // Do not swallow Create wrench actions or normal block placement when
        // holding anything other than recognised coal or raw metal.
        if (!(BlastFurnaceBlockEntity.isFuel(held) || BlastFurnaceBlockEntity.isFlux(held)
                || FurnaceRecipes.find(held) != null))
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (level.isClientSide()) return ItemInteractionResult.SUCCESS;
        if (level.getBlockEntity(pos) instanceof BlastFurnaceBlockEntity furnace && furnace.acceptHeld(player,hand))
            return ItemInteractionResult.SUCCESS;
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }
    @Override protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                                        Player player, BlockHitResult trace) {
        if (!state.getValue(ASSEMBLED)) return InteractionResult.PASS;
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof BlastFurnaceBlockEntity furnace)
            furnace.takeOutput(player);

        // No GUI, no actionbar text, no chat. Only world feedback.
        return InteractionResult.sidedSuccess(level.isClientSide());
    }
    @Override protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.getValue(ASSEMBLED) && MachineRegistry.verifyController(level, pos))
            level.scheduleTick(pos, this, 20);
    }
    @Override protected void onRemove(BlockState old, Level level, BlockPos pos, BlockState next, boolean moving) {
        if (!old.is(next.getBlock()) && level instanceof ServerLevel server) {
            BlastFurnaceMultiblock
                    .restorePortsOnControllerBreak(server, pos, old);
            if (level.getBlockEntity(pos) instanceof BlastFurnaceBlockEntity furnace) {
                furnace.removeSurfaces(server);
                Containers.dropContents(level, pos, furnace);
            }
        }
        super.onRemove(old, level, pos, next, moving);
    }
}
