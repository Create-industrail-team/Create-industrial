package net.createindustrialteam.createindustrial.client;

import net.createindustrialteam.createindustrial.items.WelderItem;
import net.createindustrialteam.createindustrial.network.WelderClickRequest;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Explicit client-to-server click path for the Welder. The vanilla right-click
 * is consumed for this one tool, avoiding inconsistent block-GUI activation
 * and repeat clicks while holding the mouse. Both hands are supported.
 * Holding ALT selects a verified air cell instead of the solid surface.
 */
public final class WelderInputClient {
    private static final boolean[] pressed = new boolean[2];
    private static boolean undoPressed;
    private static Level world;
    private WelderInputClient() {}

    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (world != mc.level || mc.screen != null || !mc.options.keyUse.isDown()) {
            pressed[0] = false;
            pressed[1] = false;
        }
        if (world != mc.level || mc.player == null || mc.level == null || mc.screen != null) {
            undoPressed = false;
            world = mc.level;
            return;
        }
        world = mc.level;
        // Sneak + left-click is a second, obvious way to delete a weld. The
        // Welder cannot mine blocks (canAttackBlock returns false). Limit the
        // server request to one per held mouse press, never once per tick.
        // Left-click is a main-hand-only action, so holding a Welder in the
        // offhand cannot accidentally remove a machine while using a sword.
        boolean undoDown = mc.player.isShiftKeyDown() && mc.options.keyAttack.isDown()
                && mc.player.getMainHandItem().getItem() instanceof WelderItem;
        if (undoDown && !undoPressed && mc.hitResult instanceof BlockHitResult hit
                && hit.getType() == HitResult.Type.BLOCK) {
            PacketDistributor.sendToServer(new WelderClickRequest(0,
                    hit.getBlockPos(), hit.getDirection(), hit.getLocation(), false, false, true));
        }
        undoPressed = undoDown;
    }

    public static void onUseKey(InputEvent.InteractionKeyMappingTriggered event) {
        Minecraft mc = Minecraft.getInstance();
        if (!event.isUseItem() || mc.player == null || mc.level == null || mc.screen != null) return;
        boolean mainWelder = mc.player.getMainHandItem().getItem() instanceof WelderItem;
        // Prevent offhand blocks from interacting when the main-hand tool is used.
        if (mainWelder && event.getHand() == InteractionHand.OFF_HAND) {
            event.setCanceled(true);
            event.setSwingHand(false);
            return;
        }
        InteractionHand hand = event.getHand();
        if (!(mc.player.getItemInHand(hand).getItem() instanceof WelderItem)) return;
        // All Welder use goes through this packet, never through a second
        // vanilla item/useOn call. Server checks every request independently.
        event.setCanceled(true);
        event.setSwingHand(false);
        int index = hand == InteractionHand.MAIN_HAND ? 0 : 1;
        if (pressed[index]) return;
        pressed[index] = true;
        // Cancel the normal use pipeline, but retain the vanilla arm swing.
        // This renders the PLAYER'S HAND holding the welder like a sword,
        // rather than replacing the hand with a floating item-only model.
        event.setSwingHand(true);
        if (mc.player.isShiftKeyDown() && (mc.hitResult == null || mc.hitResult.getType() == HitResult.Type.MISS)) {
            // Preserve sneak-right-click air to clear a stored selection.
            PacketDistributor.sendToServer(new WelderClickRequest(index,
                    BlockPos.ZERO, Direction.UP, net.minecraft.world.phys.Vec3.ZERO, true, false, true));
        } else if (WelderAirTargetClient.isAltDown(mc)) {
            BlockPos air = WelderAirTargetClient.target(mc);
            if (air != null) {
                PacketDistributor.sendToServer(new WelderClickRequest(index,
                        air, Direction.UP, net.minecraft.world.phys.Vec3.atCenterOf(air),
                        false, true, mc.player.isShiftKeyDown()));
            }
        } else if (mc.hitResult instanceof BlockHitResult hit && hit.getType() == HitResult.Type.BLOCK) {
            PacketDistributor.sendToServer(new WelderClickRequest(index,
                    hit.getBlockPos(), hit.getDirection(), hit.getLocation(),
                    false, false, mc.player.isShiftKeyDown()));
        }
    }
}
