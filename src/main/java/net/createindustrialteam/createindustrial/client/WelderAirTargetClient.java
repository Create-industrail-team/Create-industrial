package net.createindustrialteam.createindustrial.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import org.lwjgl.glfw.GLFW;

/** Client-only ALT air-point targeting. No world mutations or game input hijacks. */
public final class WelderAirTargetClient {
    private WelderAirTargetClient() {}

    public static boolean isAltDown(Minecraft mc) {
        long window = mc.getWindow().getWindow();
        return InputConstants.isKeyDown(window, GLFW.GLFW_KEY_LEFT_ALT)
                || InputConstants.isKeyDown(window, GLFW.GLFW_KEY_RIGHT_ALT);
    }

    /**
     * When looking at a block, pick the adjacent air cell on its visible face.
     * When looking into empty space, pick the air cell approximately 3.25 blocks
     * ahead of the player's eyes. The server checks line-of-sight and reach.
     */
    public static BlockPos target(Minecraft mc) {
        if (mc.level == null || mc.player == null) return null;
        BlockPos pos;
        if (mc.hitResult instanceof BlockHitResult hit && hit.getType() == HitResult.Type.BLOCK) {
            pos = hit.getBlockPos().relative(hit.getDirection());
        } else {
            double distance = Math.max(1.0, Math.min(3.25, mc.player.blockInteractionRange() - 0.75));
            pos = BlockPos.containing(mc.player.getEyePosition().add(
                    mc.player.getViewVector(1.0F).scale(distance)));
        }
        if (mc.level.isOutsideBuildHeight(pos) || !mc.level.hasChunkAt(pos)
                || !mc.level.getBlockState(pos).isAir()) return null;
        return pos.immutable();
    }
}
