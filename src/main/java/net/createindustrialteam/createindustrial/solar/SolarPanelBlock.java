package net.createindustrialteam.createindustrial.solar;

import java.util.List;
import java.util.function.Predicate;
import net.createmod.catnip.placement.IPlacementHelper;
import net.createmod.catnip.placement.PlacementHelpers;
import net.createmod.catnip.placement.PlacementOffset;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class SolarPanelBlock extends Block {
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    public static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 6, 16);
    public static final int PLACEMENT_HELPER = PlacementHelpers.register(new PanelPlacementHelper());
    public record Preview(BlockPos pos, Direction facing, boolean valid) {}

    public SolarPanelBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        if (!context.getLevel().getFluidState(context.getClickedPos()).isEmpty()) return null;
        var source = context.getLevel().getBlockState(context.getClickedPos().relative(context.getClickedFace().getOpposite()));
        Direction facing = source.getBlock() instanceof SolarPanelBlock
                ? source.getValue(FACING)
                : context.getHorizontalDirection().getOpposite();
        return defaultBlockState().setValue(FACING, facing);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
            Player player, InteractionHand hand, BlockHitResult hit) {
        if (player.isShiftKeyDown() || !player.mayBuild()) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        IPlacementHelper helper = PlacementHelpers.get(PLACEMENT_HELPER);
        if (helper.matchesItem(stack)) {
            // BlockItem.place rechecks the preview against the server world.
            return helper.getOffset(player, level, state, pos, hit)
                    .placeInWorld(level, (BlockItem) stack.getItem(), player, hand, hit);
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    public static Preview preview(Player player, Level level, BlockState state, BlockPos pos, BlockHitResult hit) {
        List<Direction> directions = IPlacementHelper.orderedByDistance(pos, hit.getLocation(), side -> side.getAxis().isHorizontal());
        Preview invalid = null;
        for (Direction side : directions) {
            BlockPos next = pos.relative(side);
            for (int distance = 1; distance < 8 && level.hasChunkAt(next); distance++) {
                if (!(level.getBlockState(next).getBlock() instanceof SolarPanelBlock)) break;
                next = next.relative(side);
            }
            boolean valid = level.hasChunkAt(next) && level.getWorldBorder().isWithinBounds(next)
                    && !level.isOutsideBuildHeight(next) && level.getBlockState(next).canBeReplaced()
                    && level.getFluidState(next).isEmpty() && player.mayUseItemAt(next, side, player.getMainHandItem())
                    && level.isUnobstructed(state, next, CollisionContext.of(player));
            Preview candidate = new Preview(next, state.getValue(FACING), valid);
            if (valid) return candidate;
            if (invalid == null) invalid = candidate;
        }
        return invalid;
    }

    private static final class PanelPlacementHelper implements IPlacementHelper {
        @Override
        public Predicate<ItemStack> getItemPredicate() {
            return stack -> stack.getItem() instanceof BlockItem item && item.getBlock() instanceof SolarPanelBlock;
        }

        @Override
        public Predicate<BlockState> getStatePredicate() {
            return state -> state.getBlock() instanceof SolarPanelBlock;
        }

        @Override
        public PlacementOffset getOffset(Player player, Level level, BlockState state, BlockPos pos, BlockHitResult hit) {
            Preview preview = preview(player, level, state, pos, hit);
            return preview != null && preview.valid()
                    ? PlacementOffset.success(preview.pos(), s -> s.setValue(FACING, preview.facing()))
                    : PlacementOffset.fail();
        }
    }
}
