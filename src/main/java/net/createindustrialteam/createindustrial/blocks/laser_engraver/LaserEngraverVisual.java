package net.createindustrialteam.createindustrial.blocks.laser_engraver;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.simibubi.create.content.kinetics.base.ShaftRenderer;
import com.simibubi.create.content.kinetics.base.ShaftVisual;
import dev.engine_room.flywheel.api.instance.Instance;
import dev.engine_room.flywheel.api.visual.DynamicVisual;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.InstanceTypes;
import dev.engine_room.flywheel.lib.instance.TransformedInstance;
import dev.engine_room.flywheel.lib.model.Models;
import dev.engine_room.flywheel.lib.visual.SimpleDynamicVisual;
import net.createindustrialteam.createindustrial.CIPartialModels;
import net.createmod.catnip.math.AngleHelper;
import net.createmod.catnip.render.CachedBuffers;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.Blocks;
import org.joml.Quaternionf;

// DISCLAIMER
// The code here is modified version of "Create: new age" by Antacrtic Garden Studios
// licesned under BSD-3-Clause license


public class LaserEngraverVisual extends ShaftRenderer<LaserEngraverBlockEntity> {
    public LaserEngraverVisual(BlockEntityRendererProvider.Context context) {
        super(context);
    }


    @Override
    protected void renderSafe(LaserEngraverBlockEntity blockEntity, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int light, int overlay) {
        EngravingBehaviour behaviour = blockEntity.getEngravingBehaviour();
        if ( behaviour.running && blockEntity.getLevel() != null) {

            var consumer = buffer.getBuffer(RenderType.lightning());
            var scale = behaviour.getRenderedLaserWidth(partialTicks);

            float scalar = (1 - scale * 0.05f) * 0.5f;
            var buf = CachedBuffers.block(Blocks.WHITE_CONCRETE.defaultBlockState());

            buf.color(100, 25, 25, 220)
                    .translate(scalar, -1.15, scalar)
                    .scale(scale * 0.05f, 1.4f, scale * 0.05f)
                    .renderInto(poseStack, consumer);

        }

        super.renderSafe(blockEntity, partialTicks, poseStack, buffer, light, overlay);
    }


}

