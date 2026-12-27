package net.createindustrialteam.createindustrial.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import net.createindustrialteam.createindustrial.CIBlockEntities;
import net.createindustrialteam.createindustrial.CreateIndustrial;
import net.createindustrialteam.createindustrial.solar.SolarPanelOutputBlock;
import net.createindustrialteam.createindustrial.solar.SolarPanelOutputBlockEntity;
import net.createmod.catnip.render.CachedBuffers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** A half shaft matches the only face advertised to Create's kinetic propagation. */
public final class SolarOutputRenderer extends KineticBlockEntityRenderer<SolarPanelOutputBlockEntity> {
    public SolarOutputRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected void renderSafe(SolarPanelOutputBlockEntity be, float partialTicks, PoseStack stack,
            MultiBufferSource buffers, int light, int overlay) {
        BlockState state = be.getBlockState();
        renderRotatingBuffer(be, CachedBuffers.partialFacing(AllPartialModels.SHAFT_HALF, state,
                state.getValue(SolarPanelOutputBlock.HORIZONTAL_FACING)),
                stack, buffers.getBuffer(RenderType.solid()), light);
    }
    @EventBusSubscriber(modid = CreateIndustrial.MODID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
    public static final class Registration {
        @SubscribeEvent
        public static void register(EntityRenderersEvent.RegisterRenderers event) {
            event.registerBlockEntityRenderer(CIBlockEntities.SOLAR_OUTPUT.get(), SolarOutputRenderer::new);
        }
    }
}
