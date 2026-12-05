package net.createindustrialteam.createindustrial.items;

import net.createindustrialteam.createindustrial.Config;
import net.createindustrialteam.createindustrial.multiblock.MachineRegistry;
import net.createindustrialteam.createindustrial.network.WelderFeedback;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

/** All world mutations happen here or in the machine definitions, never in a render callback. */
public final class WelderActions {
    private WelderActions() {}

    public static void use(ServerPlayer player, InteractionHand hand, BlockPos hit, Direction face) {
        use(player, hand, hit, face, player.isShiftKeyDown());
    }

    /** An explicit client action prevents a sneak-state packet race. All edits stay server-side. */
    public static void use(ServerPlayer player, InteractionHand hand, BlockPos hit, Direction face,
                           boolean removeWeld) {
        ServerLevel level = player.serverLevel();
        ItemStack stack = player.getItemInHand(hand);
        if (!(stack.getItem() instanceof WelderItem) || player.isSpectator() || !player.mayBuild()
                || !level.hasChunkAt(hit) || !level.getWorldBorder().isWithinBounds(hit)
                || !player.canInteractWithBlock(hit, 0) || !level.mayInteract(player, hit)) return;
        // Client input sends at most one request per physical press. A tool
        // cooldown here can silently discard the second corner during quick
        // two-click welding, so do not gate legitimate packets by tick time.

        BlockPos first = WeldSelection.first(stack, level.dimension().location().toString(), level.getGameTime());
        if (removeWeld) {
            WeldSelection.clear(stack);
            boolean released = MachineRegistry.tryDisassembleAt(level, hit, player);
            feedback(player, hand, released ? WelderFeedback.RELEASED : WelderFeedback.CLEARED,
                    hit, hit);
            effect(level, hit, released ? SoundEvents.CHAIN_BREAK : SoundEvents.LEVER_CLICK,
                    released ? .30f : .12f, released ? 5 : 0, face);
            return;
        }
        if (MachineRegistry.isMemberOfAssembled(level, hit)) {
            WeldSelection.clear(stack);
            feedback(player, hand, WelderFeedback.ALREADY, hit, hit);
            return;
        }
        // A finished blueprint assembles from ANY participating casing, even
        // when an older first-corner selection still exists on this tool.
        // Otherwise the player can get stuck waiting for a second corner.
        if (MachineRegistry.tryAssembleAt(level, hit, player)) {
            complete(player, hand, stack, hit, hit, face);
            return;
        }
        if (first == null) {
            WeldSelection.begin(stack, hit, level.dimension().location().toString(), level.getGameTime());
            feedback(player, hand, WelderFeedback.STARTED, hit, hit);
            effect(level, hit, SoundEvents.LEVER_CLICK, .24f, 2, face);
            return;
        }
        if (!WeldSelection.valid(first, hit, Config.MAX_WELD_SPAN.get(), Config.MAX_WELD_REACH.get())) {
            // An invalid second corner ends this attempt instead of leaving
            // the player trapped in an old selection that appears unresponsive.
            WeldSelection.clear(stack);
            feedback(player, hand, WelderFeedback.INVALID, first, hit);
            effect(level, hit, SoundEvents.LEVER_CLICK, .14f, 2, face);
            return;
        }
        if (MachineRegistry.tryAssembleSelection(level, first, hit, player)) {
            complete(player, hand, stack, first, hit, face);
        } else if (MachineRegistry.tryAssembleAt(level, hit, player)
                || MachineRegistry.tryAssembleAt(level, first, player)) {
            // Allow the original selected casing as the assembly trigger even
            // when the second corner was empty or not itself a machine member.
            complete(player, hand, stack, first, hit, face);
        } else {
            // Finish the attempted two-point selection with visual feedback,
            // rather than trapping the player at an invisible old first corner.
            WeldSelection.clear(stack);
            feedback(player, hand, WelderFeedback.INVALID, first, hit);
            effect(level, hit, SoundEvents.LEVER_CLICK, .19f, 8, face);
        }
    }

    public static void clearAirSelection(ServerPlayer player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!(stack.getItem() instanceof WelderItem)) return;
        WeldSelection.clear(stack);
        feedback(player, hand, WelderFeedback.CLEARED, player.blockPosition(), player.blockPosition());
    }

    private static void complete(ServerPlayer player, InteractionHand hand, ItemStack stack,
                                 BlockPos first, BlockPos last, Direction face) {
        WeldSelection.clear(stack);
        feedback(player, hand, WelderFeedback.ASSEMBLED, first, last);
        if (!player.getAbilities().instabuild) stack.hurtAndBreak(1, player,
                hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
        effect(player.serverLevel(), last, SoundEvents.ANVIL_USE, .38f, 18, face);
    }
    public static void feedback(ServerPlayer player, InteractionHand hand, int outcome, BlockPos first, BlockPos last) {
        player.inventoryMenu.broadcastChanges();
        PacketDistributor.sendToPlayer(player, new WelderFeedback(player.level().dimension().location(),
                hand == InteractionHand.MAIN_HAND ? 0 : 1, player.getInventory().selected,
                outcome, first.immutable(), last.immutable()));
    }
    private static void effect(ServerLevel level, BlockPos pos, SoundEvent sound, float volume, int sparks, Direction face) {
        level.playSound(null, pos, sound, SoundSource.BLOCKS, volume, 1f);
        if (sparks > 0) level.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                pos.getX() + .5 + face.getStepX() * .57,
                pos.getY() + .5 + face.getStepY() * .57,
                pos.getZ() + .5 + face.getStepZ() * .57,
                sparks, face.getAxis() == Direction.Axis.X ? .012 : .16,
                face.getAxis() == Direction.Axis.Y ? .012 : .16,
                face.getAxis() == Direction.Axis.Z ? .012 : .16, .018);
    }
}
