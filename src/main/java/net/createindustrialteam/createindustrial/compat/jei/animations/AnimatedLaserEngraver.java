package net.createindustrialteam.createindustrial.compat.jei.animations;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.compat.jei.category.animations.AnimatedKinetics;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.createindustrialteam.createindustrial.CIBlocks;
import net.createindustrialteam.createindustrial.CIPartialModels;
import net.createindustrialteam.createindustrial.ponder.gui.GuiBlockPartialRenderBuilder;
import net.createmod.catnip.animation.AnimationTickHolder;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.Direction;

public class AnimatedLaserEngraver extends AnimatedKinetics {

    @Override
    public void draw(GuiGraphics graphics, int xOffset, int yOffset) {
        PoseStack matrixStack = graphics.pose();
        matrixStack.pushPose();
        matrixStack.translate(xOffset, yOffset, 100);
        matrixStack.mulPose(Axis.XP.rotationDegrees(-15.5f));
        matrixStack.mulPose(Axis.YP.rotationDegrees(22.5f));
        int scale = 20;
        float laserWidth = getAnimatedLaserWidth();

        blockElement(shaft(Direction.Axis.Z))
                .rotateBlock(0, 0, getCurrentAngle())
                .scale(scale)
                .render(graphics);

        blockElement(CIBlocks.LASER_ENGRAVER.getDefaultState())
                .scale(scale)
                .render(graphics);

        blockElement(AllBlocks.DEPOT.getDefaultState())
                .atLocal(0, 2, 0)
                .scale(scale)
                .render(graphics);

        blockElement(CIPartialModels.LASER_ENGRAVER_LASER)
                .atLocal(1/2f / laserWidth, -0.125f, 1/2f / laserWidth)
                .scale(scale * laserWidth, scale * 21/16f, scale * laserWidth)
                .render(graphics);

        matrixStack.popPose();
    }

    private float getAnimatedLaserWidth() {
        float cycle = (AnimationTickHolder.getRenderTime() - offset) * 2;

        return (float)Math.sin(cycle / 10f) * 0.25f + 1.25f;
    }

    @Override
    protected GuiBlockPartialRenderBuilder blockElement(PartialModel partial) {
        return new GuiBlockPartialRenderBuilder(partial).lighting(DEFAULT_LIGHTING);
    }
}
