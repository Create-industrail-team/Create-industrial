package net.createindustrialteam.createindustrial.blocks.mechanical_spout;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.createindustrialteam.createindustrial.CIPartialModels;
import net.createmod.catnip.render.CachedBuffers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.level.block.state.BlockState;

public class MechanicalSpoutRenderer extends KineticBlockEntityRenderer<MechanicalSpoutBlockEntity> {

    public MechanicalSpoutRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public boolean shouldRenderOffScreen(MechanicalSpoutBlockEntity blockEntity) {
        return true;
    }

    @Override
    protected void renderSafe(MechanicalSpoutBlockEntity be, float partialTicks, PoseStack ms, MultiBufferSource buffer, int light, int overlay) {
        super.renderSafe(be, partialTicks, ms, buffer, light, overlay);
    }

    @Override
    protected BlockState getRenderedBlockState(MechanicalSpoutBlockEntity be) {
        return shaft(getRotationAxisOf(be));
    }
}
