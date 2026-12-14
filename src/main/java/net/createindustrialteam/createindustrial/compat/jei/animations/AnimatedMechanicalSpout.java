package net.createindustrialteam.createindustrial.compat.jei.animations;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.simibubi.create.compat.jei.category.animations.AnimatedKinetics;
import net.createindustrialteam.createindustrial.CIBlocks;
import net.createindustrialteam.createindustrial.CIPartialModels;
import net.minecraft.client.gui.GuiGraphics;

public class AnimatedMechanicalSpout extends AnimatedKinetics {

    @Override
    public void draw(GuiGraphics graphics, int xOffset, int yOffset) {
        PoseStack matrixStack = graphics.pose();
        matrixStack.pushPose();
        matrixStack.translate(xOffset, yOffset, 200);
        matrixStack.mulPose(Axis.XP.rotationDegrees(-15.5f));
        matrixStack.mulPose(Axis.YP.rotationDegrees(22.5f));
        int scale = 24;

        blockElement(CIBlocks.MECHANICAL_SPOUT.getDefaultState())
                .scale(scale)
                .render(graphics);

        blockElement(CIPartialModels.MECHANICAL_SPOUT_COGWHEEL)
                .scale(scale)
                .render(graphics);
    }
}
