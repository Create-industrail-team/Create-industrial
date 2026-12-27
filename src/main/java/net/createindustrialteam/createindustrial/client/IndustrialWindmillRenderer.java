package net.createindustrialteam.createindustrial.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import net.createindustrialteam.createindustrial.CIBlockEntities;
import net.createindustrialteam.createindustrial.CreateIndustrial;
import net.createindustrialteam.createindustrial.wind.IndustrialWindmillBearingBlockEntity;
import net.createmod.catnip.math.AngleHelper;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Create's metal bearing animation, always drawn because this BE has no Flywheel visualizer. */
public final class IndustrialWindmillRenderer extends KineticBlockEntityRenderer<IndustrialWindmillBearingBlockEntity> {
    public IndustrialWindmillRenderer(BlockEntityRendererProvider.Context context) { super(context); }

    @Override
    protected void renderSafe(IndustrialWindmillBearingBlockEntity be, float partialTicks, PoseStack stack,
                               MultiBufferSource buffers, int light, int overlay) {
        Direction facing = be.getBlockState().getValue(BlockStateProperties.FACING);
        renderRotatingBuffer(be, CachedBuffers.partialFacing(AllPartialModels.SHAFT_HALF, be.getBlockState(),
                facing.getOpposite()), stack, buffers.getBuffer(RenderType.solid()), light);

        SuperByteBuffer top = CachedBuffers.partial(AllPartialModels.BEARING_TOP, be.getBlockState());
        float angle = be.getInterpolatedAngle(partialTicks - 1);
        kineticRotationTransform(top, be, facing.getAxis(), (float) (angle / 180 * Math.PI), light);
        if (facing.getAxis().isHorizontal())
            top.rotateCentered(AngleHelper.rad(AngleHelper.horizontalAngle(facing.getOpposite())), Direction.UP);
        top.rotateCentered(AngleHelper.rad(-90 - AngleHelper.verticalAngle(facing)), Direction.EAST);
        top.renderInto(stack, buffers.getBuffer(RenderType.solid()));
    }

    @EventBusSubscriber(modid = CreateIndustrial.MODID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
    public static final class Registration {
        @SubscribeEvent
        public static void register(EntityRenderersEvent.RegisterRenderers event) {
            event.registerBlockEntityRenderer(CIBlockEntities.INDUSTRIAL_WINDMILL.get(), IndustrialWindmillRenderer::new);
        }
    }
}
