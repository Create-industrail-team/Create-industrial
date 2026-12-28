package net.createindustrialteam.createindustrial.blocks.mechanical_spout;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import com.simibubi.create.foundation.blockEntity.behaviour.fluid.SmartFluidTankBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.fluid.SmartFluidTankBehaviour.TankSegment;
import dev.engine_room.flywheel.api.visualization.VisualizationManager;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.createindustrialteam.createindustrial.CIPartialModels;
import net.createmod.catnip.platform.NeoForgeCatnipServices;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.fluids.FluidStack;

public class MechanicalSpoutRenderer extends KineticBlockEntityRenderer<MechanicalSpoutBlockEntity> {

    public MechanicalSpoutRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    //static final PartialModel[] BITS =
    //        {CIPartialModels.MECHANICAL_SPOUT_TOP, CIPartialModels.MECHANICAL_SPOUT_MIDDLE, CIPartialModels.MECHANICAL_SPOUT_BOTTOM};

    @Override
    public boolean shouldRenderOffScreen(MechanicalSpoutBlockEntity blockEntity) {
        return true;
    }

    @Override
    protected void renderSafe(MechanicalSpoutBlockEntity be, float partialTicks, PoseStack ms, MultiBufferSource buffer, int light, int overlay) {
        SmartFluidTankBehaviour tank = be.tank;
        if (tank == null)
            return;

        TankSegment primaryTank = tank.getPrimaryTank();
        FluidStack fluidStack = primaryTank.getRenderedFluid();
        float level = primaryTank.getFluidLevel()
                .getValue(partialTicks);

        if (!fluidStack.isEmpty() && level != 0) {
            boolean top = fluidStack.getFluid()
                    .getFluidType()
                    .isLighterThanAir();

            level = Math.max(level, 0.175f);
            float min = 2.5f / 16f;
            float max = min + (11 / 16f);
            float yOffset = (11 / 16f) * level;

            ms.pushPose();
            if (!top) ms.translate(0, yOffset, 0);
            else ms.translate(0, max - min, 0);

            NeoForgeCatnipServices.FLUID_RENDERER.renderFluidBox(fluidStack, min ,min - yOffset, min, max, min,
                    max, buffer, ms, light, false, true);

            ms.popPose();
        }

        int processingTime = MechanicalSpoutProcessingMethods.getProcessingTime(be.getKineticSpeed(), be.mechanicalSpoutBehaviour.mode);
        int processingTicks = be.mechanicalSpoutBehaviour.processingTicks;
        float processingPT = processingTicks - partialTicks;
        float processingProgress = 1 - (processingPT - 0) / (processingTime / 1);
        processingProgress = Mth.clamp(processingProgress, 0, 1);
        float radius = 0;

        if (!fluidStack.isEmpty() && processingProgress != -1) {
            if (processingProgress <= 0.25)
                radius = 0 - (float) Math.pow(Mth.map(processingProgress, 0, 0.25f, 0, 1), 2);
            else if (processingProgress >= 0.75)
                radius = 0 - (float) Math.pow(Mth.map(processingProgress, 0.75f, 1, 1, 0), 2);
            else
                radius = -1;
            //radius = (float) (Math.pow(((2 * processingProgress) - 1), 2) - 1);
            AABB bb = new AABB(0.5, 0, 0.5, 0.5, -1.2, 0.5).inflate(radius / 32f);
            NeoForgeCatnipServices.FLUID_RENDERER.renderFluidBox(fluidStack, (float) bb.minX, (float) bb.minY, (float) bb.minZ,
                    (float) bb.maxX, (float) bb.maxY, (float) bb.maxZ, buffer, ms, light, true, true);
        }

        /*float squeeze = (float) (Math.pow(((2 * processingProgress) - 1), 2) - 1);
        if (processingPT < 0)
            squeeze = 0;
        else if (processingPT < 4)
            squeeze = Mth.lerp(processingPT / 4f, 0, -1);
        else if (processingPT < processingTime - 4)
            squeeze = -1;
        else
            squeeze = Mth.lerp((processingPT - processingTime + 4) / 4f, -1, 0);

        ms.pushPose();
        for (PartialModel bit : BITS) {
            CachedBuffers.partial(bit, be.getBlockState())
                    .light(light)
                    .renderInto(ms, buffer.getBuffer(RenderType.solid()));
            ms.translate(0, -3 * squeeze / 32f, 0);
        }
        ms.popPose();*/

        // Only runs in ponder
        if (!VisualizationManager.supportsVisualization(be.getLevel())) {
            BlockState blockState = be.getBlockState();
            SuperByteBuffer cogwheelRender = CachedBuffers.partial(CIPartialModels.MECHANICAL_SPOUT_COGWHEEL, blockState);
            standardKineticRotationTransform(cogwheelRender, be, light)
                    .renderInto(ms, buffer.getBuffer(RenderType.solid()));
        }
    }

    @Override
    protected BlockState getRenderedBlockState(MechanicalSpoutBlockEntity be) {
        return shaft(getRotationAxisOf(be));
    }
}
