package net.createindustrialteam.createindustrial.client;

import net.createindustrialteam.createindustrial.CreateIndustrial;
import net.createindustrialteam.createindustrial.solar.SolarPanelBlock;
import net.createmod.catnip.outliner.Outliner;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/** Successful translucent previews use Create's placement renderer; blocked targets get a red frame. */
@EventBusSubscriber(modid = CreateIndustrial.MODID, value = Dist.CLIENT)
public final class SolarPlacementClient {
    private static final Object INVALID_GHOST = new Object();

    private SolarPlacementClient() {}

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || mc.player.isShiftKeyDown() || mc.player.isSpectator()) return;
        var held = mc.player.getMainHandItem();
        if (!(held.getItem() instanceof BlockItem item) || !(item.getBlock() instanceof SolarPanelBlock)) return;
        if (!(mc.hitResult instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK) return;
        var state = mc.level.getBlockState(hit.getBlockPos());
        if (!(state.getBlock() instanceof SolarPanelBlock)) return;
        var preview = SolarPanelBlock.preview(mc.player, mc.level, state, hit.getBlockPos(), hit);
        if (preview != null && !preview.valid()) {
            var pos = preview.pos();
            Outliner.getInstance().showAABB(INVALID_GHOST, new AABB(pos.getX(), pos.getY(), pos.getZ(), pos.getX() + 1, pos.getY() + .125, pos.getZ() + 1))
                    .colored(0xE64A3F).disableLineNormals().lineWidth(1 / 32f);
        }
    }
}
