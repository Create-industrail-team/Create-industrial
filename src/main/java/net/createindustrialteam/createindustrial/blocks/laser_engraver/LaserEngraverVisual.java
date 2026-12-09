package net.createindustrialteam.createindustrial.blocks.laser_engraver;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.simibubi.create.content.kinetics.base.ShaftRenderer;
import com.simibubi.create.content.kinetics.base.ShaftVisual;
import dev.engine_room.flywheel.api.instance.Instance;
import dev.engine_room.flywheel.api.visual.BlockEntityVisual;
import dev.engine_room.flywheel.api.visual.DynamicVisual;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.InstanceTypes;
import dev.engine_room.flywheel.lib.instance.TransformedInstance;
import dev.engine_room.flywheel.lib.model.Models;
import dev.engine_room.flywheel.lib.visual.SimpleDynamicVisual;
import net.createindustrialteam.createindustrial.CIPartialModels;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.createmod.catnip.math.AngleHelper;
import net.createmod.catnip.render.CachedBuffers;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Blocks;
import org.checkerframework.common.subtyping.qual.Bottom;
import org.joml.Quaternionf;



// TODO: FIX LASER

public class LaserEngraverVisual extends ShaftRenderer<LaserEngraverBlockEntity> {
    public LaserEngraverVisual(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    private static final float PIVOT_X = 0.3536f / 16f;
    private static final float PIVOT_Z = 0f;
    private static final float PIVOT_Y = 16.5f / 16f;
    // i have no fucking idea what the fuck is this
    // if yall ask me i will fucking slime yall out



    @Override
    protected void renderSafe(LaserEngraverBlockEntity blockEntity, float partialTicks, PoseStack poseStack,
                              MultiBufferSource buffer, int light, int overlay) {
        EngravingBehaviour behaviour = blockEntity.getEngravingBehaviour();

        float s = behaviour.getRenderedLaserWidth(partialTicks);
        float w = s;
        float length = 1.3f;

        // i made a lil time buffer idk how its lowk called im proud of ts kinda

        if (behaviour.isVisible() && blockEntity.getLevel() != null) {



            CachedBuffers.partial(CIPartialModels.LASER_ENGRAVER_LASER, blockEntity.getBlockState())
                    .light(LightTexture.FULL_BRIGHT)
                    .translate(0.5f, 0.125f, 0.5f)
                    .scale(w, length, w)
                    .translate(-PIVOT_X, -PIVOT_Y, -PIVOT_Z)
                    .renderInto(poseStack, buffer.getBuffer(RenderType.solid()));
        }


        super.renderSafe(blockEntity, partialTicks, poseStack, buffer, light, overlay);
    }
    }
