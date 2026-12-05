package net.createindustrialteam.createindustrial.items;

import net.createindustrialteam.createindustrial.network.WelderFeedback;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.server.level.ServerPlayer;

/** Own machine tool. Vanilla's use packet reaches the early item hook on both sides. */
public final class WelderItem extends Item {
    public WelderItem(Properties properties) { super(properties); }

    @Override public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null || player.isSpectator() || !player.mayBuild()) return InteractionResult.FAIL;
        if (player instanceof ServerPlayer serverPlayer) {
            WelderActions.use(serverPlayer, context.getHand(), context.getClickedPos(), context.getClickedFace());
        }
        // SUCCESS stops block activation and the later useOn fallback. This hook
        // also avoids treating a multi-block state change as one block placement.
        return InteractionResult.SUCCESS;
    }

    @Override public InteractionResult useOn(UseOnContext context) {
        return onItemUseFirst(context.getItemInHand(), context);
    }

    @Override public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!player.isShiftKeyDown()) return InteractionResultHolder.pass(stack);
        if (player instanceof ServerPlayer serverPlayer) {
            WeldSelection.clear(stack);
            WelderActions.feedback(serverPlayer, hand, WelderFeedback.CLEARED,
                    player.blockPosition(), player.blockPosition());
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    @Override public boolean canAttackBlock(BlockState state, Level level, BlockPos pos, Player player) {
        return false;
    }
    @Override public boolean shouldCauseReequipAnimation(ItemStack before, ItemStack after, boolean slotChanged) {
        return slotChanged || before.getItem() != after.getItem();
    }
    @Override public void inventoryTick(ItemStack stack, Level level, net.minecraft.world.entity.Entity entity,
                                        int inventorySlot, boolean selected) {
        if (!level.isClientSide() && entity instanceof Player player
                && !selected && player.getOffhandItem() != stack) WeldSelection.clear(stack);
    }
    @Override public boolean onDroppedByPlayer(ItemStack stack, Player player) {
        if (!player.level().isClientSide()) WeldSelection.clear(stack);
        return true;
    }
    public static BlockPos getStart(ItemStack stack, String dimension, long now) {
        return WeldSelection.first(stack, dimension, now);
    }
    public static boolean validSize(BlockPos first, BlockPos second, int span, int distance) {
        return WeldSelection.valid(first, second, span, distance);
    }
}
