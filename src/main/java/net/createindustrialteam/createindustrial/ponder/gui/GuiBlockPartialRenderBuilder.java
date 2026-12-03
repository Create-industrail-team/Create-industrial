package net.createindustrialteam.createindustrial.ponder.gui;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.createmod.catnip.gui.ILightingSettings;
import net.createmod.catnip.gui.UIRenderHelper;
import net.createmod.catnip.gui.element.GuiGameElement;

// Base version of this class can't scale differently per axis, this fixes that
public class GuiBlockPartialRenderBuilder extends GuiGameElement.GuiBlockPartialRenderBuilder {
    protected double scaleX = 1, scaleY = 1, scaleZ = 1;

    public GuiBlockPartialRenderBuilder(PartialModel partial) {
        super(partial);
    }

    public GuiBlockPartialRenderBuilder scale(double scaleX, double scaleY, double scaleZ) {
        this.scaleX = scaleX;
        this.scaleY = scaleY;
        this.scaleZ = scaleZ;
        this.scale = scaleY;
        return this;
    }

    @Override
    public GuiBlockPartialRenderBuilder scale(double scale) {
        this.scaleX = scale;
        this.scaleY = scale;
        this.scaleZ = scale;
        return this;
    }

    @Override
    public GuiBlockPartialRenderBuilder lighting(ILightingSettings lighting) {
        super.lighting(lighting);

        return this;
    }

    protected void transformMatrix(PoseStack poseStack) {
        /*poseStack.translate(x, y, z);
        poseStack.scale((float) scaleX, (float) scaleY, (float) scaleZ);
        poseStack.translate(xLocal, yLocal, zLocal);
        UIRenderHelper.flipForGuiRender(poseStack);
        poseStack.translate(rotationOffset.x, rotationOffset.y, rotationOffset.z);
        poseStack.mulPose(Axis.ZP.rotationDegrees((float) zRot));
        poseStack.mulPose(Axis.XP.rotationDegrees((float) xRot));
        poseStack.mulPose(Axis.YP.rotationDegrees((float) yRot));
        poseStack.translate(-rotationOffset.x, -rotationOffset.y, -rotationOffset.z);*/

        //super.transformMatrix(poseStack);
        poseStack.translate(x, y, z);
        poseStack.scale((float) scaleX, (float) scaleY, (float) scaleZ);
        poseStack.translate(xLocal, yLocal, zLocal);
        UIRenderHelper.flipForGuiRender(poseStack);
        poseStack.translate(rotationOffset.x, rotationOffset.y, rotationOffset.z);
        poseStack.mulPose(Axis.ZP.rotationDegrees((float) zRot));
        poseStack.mulPose(Axis.XP.rotationDegrees((float) xRot));
        poseStack.mulPose(Axis.YP.rotationDegrees((float) yRot));
        poseStack.translate(-rotationOffset.x, -rotationOffset.y, -rotationOffset.z);
    }

    @Override
    public GuiBlockPartialRenderBuilder atLocal(double x, double y, double z) {
        super.atLocal(x, y, z);
        return this;
    }
}
