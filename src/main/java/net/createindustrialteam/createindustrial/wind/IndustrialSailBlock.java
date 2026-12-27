package net.createindustrialteam.createindustrial.wind;

import com.simibubi.create.api.contraption.BlockMovementChecks;
import com.simibubi.create.api.contraption.BlockMovementChecks.CheckResult;
import com.simibubi.create.content.contraptions.bearing.SailBlock;
import com.simibubi.create.foundation.block.WrenchableDirectionalBlock;
import java.util.List;
import java.util.function.Predicate;
import net.createmod.catnip.placement.IPlacementHelper;
import net.createmod.catnip.placement.PlacementHelpers;
import net.createmod.catnip.placement.PlacementOffset;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShearsItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Rigid aluminum rotor panel, attached through Create's public contraption API. */
public final class IndustrialSailBlock extends WrenchableDirectionalBlock {
    private static final VoxelShape Z_PANEL = Block.box(0, 0, 6, 16, 16, 10);
    private static final VoxelShape X_PANEL = Block.box(6, 0, 0, 10, 16, 16);
    private static final VoxelShape Y_PANEL = Block.box(0, 6, 0, 16, 10, 16);
    private static final int PLACEMENT = PlacementHelpers.register(new PlacementHelper());

    static {
        // These are the exact two rules used for SailBlock in Create's movement checks.
        BlockMovementChecks.registerAttachedCheck((state, level, pos, direction) ->
                state.getBlock() instanceof IndustrialSailBlock
                        ? CheckResult.of(direction.getAxis() != state.getValue(FACING).getAxis()) : CheckResult.PASS);
        BlockMovementChecks.registerNotSupportiveCheck((state, direction) ->
                state.getBlock() instanceof IndustrialSailBlock
                        ? CheckResult.of(direction.getAxis() == state.getValue(FACING).getAxis()) : CheckResult.PASS);
    }

    public IndustrialSailBlock(Properties properties) { super(properties); }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = super.getStateForPlacement(context);
        return state == null ? null : state.setValue(FACING, state.getValue(FACING).getOpposite());
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        if (stack.getItem() instanceof ShearsItem || DyeColor.getColor(stack) != null)
            return ItemInteractionResult.FAIL;
        IPlacementHelper helper = PlacementHelpers.get(PLACEMENT);
        if (!player.isShiftKeyDown() && player.mayBuild() && helper.matchesItem(stack)) {
            helper.getOffset(player, level, state, pos, hit)
                    .placeInWorld(level, (BlockItem) stack.getItem(), player, hand, hit);
            return ItemInteractionResult.SUCCESS;
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return switch (state.getValue(FACING).getAxis()) {
            case X -> X_PANEL;
            case Y -> Y_PANEL;
            case Z -> Z_PANEL;
        };
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return getShape(state, level, pos, context);
    }

    @Override
    public void fallOn(Level level, BlockState state, BlockPos pos, Entity entity, float distance) {
        entity.causeFallDamage(distance, 1.0F, level.damageSources().fall());
    }

    @Override
    public void updateEntityAfterFallOn(BlockGetter level, Entity entity) {
        Vec3 movement = entity.getDeltaMovement();
        entity.setDeltaMovement(movement.x, 0, movement.z);
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) { return false; }

    private static final class PlacementHelper implements IPlacementHelper {
        @Override public Predicate<ItemStack> getItemPredicate() {
            return stack -> stack.getItem() instanceof BlockItem item
                    && (item.getBlock() instanceof IndustrialSailBlock || item.getBlock() instanceof SailBlock);
        }
        @Override public Predicate<BlockState> getStatePredicate() {
            return state -> state.getBlock() instanceof IndustrialSailBlock || state.getBlock() instanceof SailBlock;
        }
        @Override
        public PlacementOffset getOffset(Player player, Level world, BlockState state, BlockPos pos, BlockHitResult hit) {
            List<Direction> directions = IPlacementHelper.orderedByDistanceExceptAxis(pos, hit.getLocation(),
                    state.getValue(FACING).getAxis(), direction -> world.getBlockState(pos.relative(direction)).canBeReplaced());
            if (directions.isEmpty()) return PlacementOffset.fail();
            return PlacementOffset.success(pos.relative(directions.getFirst()),
                    placed -> placed.setValue(FACING, state.getValue(FACING)));
        }
    }
}
