package net.createindustrialteam.createindustrial.client;

import net.createindustrialteam.createindustrial.Config;
import net.createindustrialteam.createindustrial.items.WeldSelection;
import net.createindustrialteam.createindustrial.items.WelderItem;
import net.createindustrialteam.createindustrial.multiblock.MachineInspection;
import net.createindustrialteam.createindustrial.multiblock.MachineRegistry;
import net.createindustrialteam.createindustrial.network.WelderFeedback;
import net.createmod.catnip.outliner.Outliner;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/** Golden selection; every corner and assembly response is server-authoritative. */
public final class WelderSelectionClient {
    private static final Object START = new Object(), REGION = new Object(), CONFIRMED = new Object();
    private static final Object MISSING = new Object(), BLOCKED = new Object(), BLUEPRINT = new Object(), AIR_POINT = new Object();
    private static Level world;
    private static int slot = -1;
    private static InteractionHand activeHand;
    private static AABB recent;
    private static long recentUntil, inspectAt;
    private static MachineInspection inspection;
    private static BlockPos inspectTarget;
    private static BlockPos confirmedStart;
    private static long confirmedStartUntil;
    private static boolean hasServerSelectionState;
    private static boolean recentFailed;
    private static final int GOLD = 0xD9A928;
    private static final int GOLD_FOCUS = 0xFFDF59;
    private static final int GOLD_DIM = 0x927426;
    private static final int INVALID_RED = 0xCB644B;
    private static final int BLOCKED_RED = 0xE3644C;

    private WelderSelectionClient() {}

    public static void accept(WelderFeedback message) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || !mc.level.dimension().location().equals(message.dimension())) return;
        InteractionHand hand = message.hand() == 0 ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
        if (!(mc.player.getItemInHand(hand).getItem() instanceof WelderItem)) return;
        if (hand == InteractionHand.MAIN_HAND && mc.player.getInventory().selected != message.slot()) return;
        bind(mc.level, hand, mc.player.getInventory().selected);
        hasServerSelectionState = true;
        inspectAt = 0;
        WeldedMachineOutlinesClient.invalidate();
        if (message.outcome() == WelderFeedback.STARTED) {
            confirmedStart = message.first();
            confirmedStartUntil = mc.level.getGameTime() + 20L * 45L;
            recent = null;
            return;
        }
        confirmedStart = null;
        if (message.outcome() == WelderFeedback.ASSEMBLED || message.outcome() == WelderFeedback.ALREADY) {
            recentFailed = false;
            recent = WeldSelection.bounds(message.first(), message.second());
            var machine = MachineRegistry.previewAt(mc.level, message.second());
            if (machine != null && message.first().equals(message.second()))
                recent = machine.definition().outlineBounds(mc.level, machine.controller());
            recentUntil = mc.level.getGameTime() + 16;
        } else if (message.outcome() == WelderFeedback.CLEARED
                || message.outcome() == WelderFeedback.RELEASED) {
            recent = null;
        } else if (message.outcome() == WelderFeedback.INVALID) {
            recentFailed = true;
            recent = WeldSelection.bounds(message.first(), message.second());
            recentUntil = mc.level.getGameTime() + 8;
            inspection = null;
            inspectAt = 0;
        }
    }

    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null || mc.player.isSpectator()) { clear(); return; }
        InteractionHand hand = mc.player.getMainHandItem().getItem() instanceof WelderItem
                ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
        ItemStack stack = mc.player.getItemInHand(hand);
        if (!(stack.getItem() instanceof WelderItem)) { clear(); return; }
        bind(mc.level, hand, mc.player.getInventory().selected);
        long now = mc.level.getGameTime();
        if (recent != null && now < recentUntil)
            Outliner.getInstance().showAABB(CONFIRMED, recent).colored(recentFailed ? INVALID_RED : GOLD_FOCUS)
                    .disableLineNormals().lineWidth(1/20f);
        else recent = null;

        // Once a server acknowledgement arrives for this held stack, use it
        // rather than waiting for CUSTOM_DATA inventory synchronization.
        BlockPos first = hasServerSelectionState ? confirmedStart
                : WeldSelection.first(stack, mc.level.dimension().location().toString(), now);
        if (hasServerSelectionState && now > confirmedStartUntil) {
            confirmedStart = null;
            first = null;
        }
        // ALT targets actual air cells; the same target is sent in the click packet.
        boolean airMode = WelderAirTargetClient.isAltDown(mc);
        BlockPos target = airMode ? WelderAirTargetClient.target(mc)
                : mc.hitResult instanceof BlockHitResult hit && hit.getType() == HitResult.Type.BLOCK
                    ? hit.getBlockPos() : null;
        if (airMode && target != null)
            Outliner.getInstance().showAABB(AIR_POINT, new AABB(target))
                    .colored(GOLD_FOCUS).disableLineNormals().lineWidth(1/14f);
        if (first != null) {
            Outliner.getInstance().showAABB(START, new AABB(first)).colored(GOLD_FOCUS)
                    .disableLineNormals().lineWidth(1/18f);
            if (target != null) {
                boolean valid = WeldSelection.valid(first, target,
                        Config.MAX_WELD_SPAN.get(), Config.MAX_WELD_REACH.get());
                // A hard renderer guard also covers teleports with a stale first corner.
                if (first.distSqr(target) <= 4096)
                    Outliner.getInstance().showAABB(REGION, WeldSelection.bounds(first, target))
                            .colored(valid ? GOLD : GOLD_DIM).disableLineNormals()
                            .lineWidth(valid ? 1/26f : 1/14f);
            }
        }
        // Explain invalid structure visually instead of silently doing nothing.
        if (target == null) { inspection = null; return; }
        if (!target.equals(inspectTarget) || now >= inspectAt) {
            inspectTarget = target.immutable();
            inspectAt = now + 6;
            var candidate = MachineRegistry.previewAt(mc.level,target);
            inspection = candidate == null || candidate.definition().isAssembled(mc.level.getBlockState(candidate.controller()))
                    ? null : candidate.definition().inspect(mc.level,candidate.controller());
        }
        if (inspection == null || !inspection.loaded()) return;
        Outliner.getInstance().showAABB(BLUEPRINT, inspection.bounds()).colored(GOLD_DIM)
                .disableLineNormals().lineWidth(1/48f);
        if (!inspection.missing().isEmpty())
            Outliner.getInstance().showCluster(MISSING, inspection.missing()).colored(GOLD_FOCUS)
                    .disableLineNormals().lineWidth(1/24f);
        if (!inspection.obstructed().isEmpty())
            Outliner.getInstance().showCluster(BLOCKED, inspection.obstructed()).colored(BLOCKED_RED)
                    .disableLineNormals().lineWidth(1/14f);
    }
    private static void bind(Level level, InteractionHand hand, int selected) {
        if (world != level || activeHand != hand || slot != selected) clear();
        world = level; activeHand = hand; slot = selected;
    }
    private static void clear() {
        world = null; slot = -1; activeHand = null; recent = null;
        inspectAt = 0; inspection = null; inspectTarget = null;
        confirmedStart = null; confirmedStartUntil = 0; hasServerSelectionState = false;
        recentFailed = false;
    }
}
