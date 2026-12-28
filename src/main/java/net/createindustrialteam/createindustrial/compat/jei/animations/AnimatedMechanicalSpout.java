package net.createindustrialteam.createindustrial.compat.jei.animations;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.compat.jei.category.animations.AnimatedKinetics;
import net.createindustrialteam.createindustrial.CIBlocks;
import net.createindustrialteam.createindustrial.CIPartialModels;
import net.createindustrialteam.createindustrial.blocks.mechanical_spout.MechanicalSpoutBehaviour;
import net.createindustrialteam.createindustrial.blocks.mechanical_spout.MechanicalSpoutBehaviour.Mode;
import net.createmod.catnip.animation.AnimationTickHolder;
import net.createmod.catnip.gui.UIRenderHelper;
import net.createmod.catnip.platform.NeoForgeCatnipServices;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;

import java.util.List;

public class AnimatedMechanicalSpout extends AnimatedKinetics {

    private List<FluidStack> fluids;
    private Mode mode;

    public AnimatedMechanicalSpout withFluids(List<FluidStack> fluids) {
        this.fluids = fluids;
        return this;
    }

    public AnimatedMechanicalSpout setMode(Mode mode) {
        this.mode = mode;
        return this;
    }

    @Override
    public void draw(GuiGraphics graphics, int xOffset, int yOffset) {
        PoseStack matrixStack = graphics.pose();
        matrixStack.pushPose();
        matrixStack.translate(xOffset, yOffset, 100);
        matrixStack.mulPose(Axis.XP.rotationDegrees(-15.5f));
        matrixStack.mulPose(Axis.YP.rotationDegrees(22.5f));
        int scale = 20;

        blockElement(CIBlocks.MECHANICAL_SPOUT.getDefaultState())
                .scale(scale)
                .render(graphics);

        float cycle = (AnimationTickHolder.getRenderTime() - offset * 8) % 30;
        float squeeze = cycle < 20 ? Mth.sin((float) (cycle / 20f * Math.PI)) : 0;
        squeeze *= 20;

        blockElement(CIPartialModels.MECHANICAL_SPOUT_COGWHEEL)
                .rotateBlock(0, getCurrentAngle() * 2, 0)
                .scale(scale)
                .render(graphics);

        matrixStack.pushPose();

        matrixStack.popPose();

        blockElement(AllBlocks.DEPOT.getDefaultState())
                .atLocal(0, 2, 0)
                .scale(scale)
                .render(graphics);

        float width = 1 / 128f * squeeze;
        matrixStack.translate(scale / 2f, scale * 1.5f, scale / 2f);
        UIRenderHelper.flipForGuiRender(matrixStack);
        matrixStack.scale(16, 16, 16);
        matrixStack.translate(-0.5f, 0, -0.5f);
        float from = -width / 2 + 0.5f;
        float to = width / 2 + 0.5f;
        FluidStack fluidStack = fluids.get(0);
        NeoForgeCatnipServices.FLUID_RENDERER.renderFluidBox(fluidStack, from, 0, from, to, 2, to, graphics.bufferSource(), matrixStack, LightTexture.FULL_BRIGHT, false, true);
        graphics.flush();
        Lighting.setupFor3DItems();

        matrixStack.popPose();


    }
}
