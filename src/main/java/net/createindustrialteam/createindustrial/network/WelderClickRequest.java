package net.createindustrialteam.createindustrial.network;

import net.createindustrialteam.createindustrial.items.WelderActions;
import net.createindustrialteam.createindustrial.items.WelderItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.ClipContext;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * One request per deliberate use/undo press. Coordinates are NEVER blindly trusted:
 * hand, permissions, reach, chunk, world border and line-of-sight are checked
 * before dispatching to the server-owned machine assembly logic.
 */
public record WelderClickRequest(int handIndex, BlockPos block, Direction face, Vec3 hitLocation, boolean clearInAir, boolean selectAir, boolean removeWeld)
        implements CustomPacketPayload {
    public static final Type<WelderClickRequest> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath("createindustrial", "welder_click"));
    public static final StreamCodec<RegistryFriendlyByteBuf, WelderClickRequest> CODEC = new StreamCodec<>() {
        @Override public WelderClickRequest decode(RegistryFriendlyByteBuf buf) {
            return new WelderClickRequest(buf.readUnsignedByte(), buf.readBlockPos(),
                    buf.readEnum(Direction.class), buf.readVec3(), buf.readBoolean(), buf.readBoolean(), buf.readBoolean());
        }
        @Override public void encode(RegistryFriendlyByteBuf buf, WelderClickRequest request) {
            buf.writeByte(request.handIndex());
            buf.writeBlockPos(request.block());
            buf.writeEnum(request.face());
            buf.writeVec3(request.hitLocation());
            buf.writeBoolean(request.clearInAir());
            buf.writeBoolean(request.selectAir());
            buf.writeBoolean(request.removeWeld());
        }
    };
    @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }

    public static void receive(WelderClickRequest packet, IPayloadContext context) {
        // NeoForge runs this handler on the game thread by default. The explicit
        // enqueueWork is compatible with both main-thread and network executors.
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player)
                apply(player, packet);
        });
    }

    public static void apply(ServerPlayer player, WelderClickRequest packet) {
        if (packet.handIndex() < 0 || packet.handIndex() > 1) return;
        InteractionHand hand = packet.handIndex() == 0 ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
        ItemStack held = player.getItemInHand(hand);
        if (!(held.getItem() instanceof WelderItem) || player.isSpectator() || !player.mayBuild()) return;
        if (packet.clearInAir()) {
            if (packet.removeWeld()) WelderActions.clearAirSelection(player, hand);
            return;
        }
        BlockPos target = packet.block();
        if (!player.serverLevel().hasChunkAt(target)
                || !player.serverLevel().getWorldBorder().isWithinBounds(target)
                || !player.canInteractWithBlock(target, 0)
                || !player.serverLevel().mayInteract(player, target)) return;
        if (packet.selectAir()) {
            // This branch is intentionally separate from solid-block clicks.
            // Never trust a claimed air block without a server-side ray check.
            if (!player.serverLevel().getBlockState(target).isAir()) return;
            Vec3 eye = player.getEyePosition();
            Vec3 center = Vec3.atCenterOf(target);
            double maxReach = player.blockInteractionRange() + 0.25;
            if (eye.distanceToSqr(center) > maxReach * maxReach) return;
            HitResult sight = player.serverLevel().clip(new ClipContext(eye, center,
                    ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, player));
            if (sight.getType() != HitResult.Type.MISS) return;
            WelderActions.use(player, hand, target, Direction.UP, packet.removeWeld());
            return;
        }
        // The precise client ray-hit is less likely to be obscured than the
        // block's center when only one exposed corner of a machine is visible.
        // Bound-check it first: no coordinates outside the selected block.
        Vec3 clicked = packet.hitLocation();
        if (!Double.isFinite(clicked.x) || !Double.isFinite(clicked.y)
                || !Double.isFinite(clicked.z)
                || !new net.minecraft.world.phys.AABB(target).inflate(0.025).contains(clicked)) return;
        Vec3 eye = player.getEyePosition();
        // Step slightly inside the hit face so the ray unambiguously strikes
        // the selected block instead of ending exactly on a block boundary.
        Vec3 targetPoint = clicked.add(-packet.face().getStepX() * 0.045,
                -packet.face().getStepY() * 0.045, -packet.face().getStepZ() * 0.045);
        HitResult visible = player.serverLevel().clip(new ClipContext(eye, targetPoint,
                ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, player));
        if (!(visible instanceof BlockHitResult seen) || !seen.getBlockPos().equals(target)) return;
        WelderActions.use(player, hand, target, packet.face(), packet.removeWeld());
    }
}
