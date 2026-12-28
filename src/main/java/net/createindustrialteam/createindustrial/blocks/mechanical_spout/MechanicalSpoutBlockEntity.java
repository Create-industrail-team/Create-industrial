package net.createindustrialteam.createindustrial.blocks.mechanical_spout;

import com.simibubi.create.content.kinetics.base.IRotate;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.belt.transport.TransportedItemStack;
import com.simibubi.create.content.processing.sequenced.SequencedAssemblyRecipe;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.fluid.SmartFluidTankBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.fluid.SmartFluidTankBehaviour.TankSegment;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.INamedIconOptions;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.ScrollOptionBehaviour;
import com.simibubi.create.foundation.fluid.SmartFluidTank;
import net.createindustrialteam.createindustrial.CIBlockEntities;
import net.createindustrialteam.createindustrial.CILang;
import net.createindustrialteam.createindustrial.CIRecipeTypes;
import net.createindustrialteam.createindustrial.blocks.mechanical_spout.MechanicalSpoutBehaviour.MechanicalSpoutSpecifics;
import net.createindustrialteam.createindustrial.blocks.mechanical_spout.recipe.PressureCuttingRecipe;
import net.createindustrialteam.createindustrial.gui.CIIcons;
import net.createmod.catnip.lang.Lang;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.fluids.FluidStack;

import java.util.List;
import java.util.Optional;

import static net.createindustrialteam.createindustrial.blocks.mechanical_spout.MechanicalSpoutBehaviour.Mode.FILLING;
import static net.createindustrialteam.createindustrial.blocks.mechanical_spout.MechanicalSpoutBehaviour.Mode.HIGH_PRESSURE_CUTTING;
import static net.createindustrialteam.createindustrial.blocks.mechanical_spout.MechanicalSpoutBehaviour.Mode.SUPER_HIGH_PRESSURE_CUTTING;

public class MechanicalSpoutBlockEntity extends KineticBlockEntity implements MechanicalSpoutSpecifics {

    protected MechanicalSpoutBehaviour mechanicalSpoutBehaviour;

    protected ScrollOptionBehaviour<SelectionMode> selectionMode;

    SmartFluidTankBehaviour tank;


    public MechanicalSpoutBehaviour getMechanicalSpoutBehaviour() {
        return mechanicalSpoutBehaviour;
    }

    public void setMode(SelectionMode mode) {
        selectionMode.setValue(mode.ordinal());
    }

    public MechanicalSpoutBlockEntity(BlockEntityType<?> typeIn, BlockPos pos, BlockState state) {
        super(typeIn, pos, state);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(
                Capabilities.FluidHandler.BLOCK,
                CIBlockEntities.MECHANICAL_SPOUT_BLOCK.get(),
                (be, context) -> {
                    if (context != Direction.DOWN)
                        return be.tank.getCapability();
                    return null;
                }
        );
    }

    @Override
    protected AABB createRenderBoundingBox() {
        return super.createRenderBoundingBox().expandTowards(0, -2, 0);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        tank = SmartFluidTankBehaviour.single(this, 8000);
        behaviours.add(tank);

        mechanicalSpoutBehaviour = new MechanicalSpoutBehaviour(this);
        behaviours.add(mechanicalSpoutBehaviour);

        selectionMode = new ScrollOptionBehaviour<>(SelectionMode.class,
                CILang.translateDirect("mechanical_spout.mode_selection"), this, new MechanicalSpoutModeSlot()); //fix this
        behaviours.add(selectionMode);
    }

    @Override
    public boolean tryProcessFilling(TransportedItemStack input, List<ItemStack> outputList, boolean simulate) {
        if (!MechanicalSpoutProcessingMethods.canItemBeProcessed(level, input.stack, FILLING))
            return false;
        if (MechanicalSpoutProcessingMethods.getRequiredAmountForItem(level, input.stack, getCurrentFluidInTank(), FILLING) == -1)
            return false;
        return true;
    }

    @Override
    public boolean tryProcessPressureCutting(TransportedItemStack input, List<ItemStack> outputList, boolean simulate) {
        if (!MechanicalSpoutProcessingMethods.canItemBeProcessed(level, input.stack, HIGH_PRESSURE_CUTTING))
            return false;
        if (MechanicalSpoutProcessingMethods.getRequiredAmountForItem(level, input.stack, getCurrentFluidInTank(), HIGH_PRESSURE_CUTTING) == -1)
            return false;
        return true;
    }

    @Override
    public boolean tryProcessSuperPressureCutting(TransportedItemStack input, List<ItemStack> outputList, boolean simulate) {
        if (!MechanicalSpoutProcessingMethods.canItemBeProcessed(level, input.stack, SUPER_HIGH_PRESSURE_CUTTING))
            return false;
        if (MechanicalSpoutProcessingMethods.getRequiredAmountForItem(level, input.stack, getCurrentFluidInTank(), SUPER_HIGH_PRESSURE_CUTTING) == -1)
            return false;
        return true;
    }

    @Override
    public boolean isSpeedRequirementFulfilled() {
        float minSpeed = switch(mechanicalSpoutBehaviour.mode) {
            case FILLING -> 0;
            case HIGH_PRESSURE_CUTTING -> 32;
            case SUPER_HIGH_PRESSURE_CUTTING -> 128;
        };

        if (Math.abs(getSpeed()) < minSpeed)
            return false;

        return super.isSpeedRequirementFulfilled();
    }

    @Override
    public boolean isFastEnough() {
        return isSpeedRequirementFulfilled();
    }

    public Optional<RecipeHolder<PressureCuttingRecipe>> getRecipe(ItemStack item) {
        Optional<RecipeHolder<PressureCuttingRecipe>> assemblyRecipe =
                SequencedAssemblyRecipe.getRecipe(level, item, CIRecipeTypes.PRESSURE_CUTTING.getType(), PressureCuttingRecipe.class);
        if (assemblyRecipe.isPresent())
            return assemblyRecipe;

        return CIRecipeTypes.PRESSURE_CUTTING.find(new SingleRecipeInput(item), level);
    }

    @Override
    public SelectionMode getMode() {
        return selectionMode.get();
    }

    @Override
    public FluidStack getCurrentFluidInTank() {
        return tank.getPrimaryHandler()
                .getFluid();
    }

    @Override
    public SmartFluidTank getTankHandler() {
        return tank.getPrimaryHandler();
    }

    @Override
    public TankSegment getTank() {
        return tank.getPrimaryTank();
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        CILang.translate("tooltip.mechanical_spout.header").
                forGoggles(tooltip);

        MechanicalSpoutBehaviour.Mode mode = mechanicalSpoutBehaviour.mode;
        if (mode != null) {
            //System.out.println(mode.toString() + ", " + mode.name());
            CILang.translate("tooltip.mechanical_spout." + mode.toString())
                    .style(ChatFormatting.YELLOW)
                    .forGoggles(tooltip);
        }

        containedFluidTooltip(tooltip, isPlayerSneaking,
                level.getCapability(Capabilities.FluidHandler.BLOCK, worldPosition, null));
        // Change header for fluid info to gray
        MutableComponent comp = (MutableComponent)tooltip.get(1);
        comp.withStyle(s -> s.withColor(ChatFormatting.GRAY));

        float stressAtBase = calculateStressApplied();
        if (IRotate.StressImpact.isEnabled() && !Mth.equal(stressAtBase, 0)) {
            tooltip.add(CommonComponents.EMPTY);
            addStressImpactStats(tooltip, stressAtBase);
        }
        return true;
    }

    @Override
    public float getKineticSpeed() {
        return getSpeed();
    }

    public enum SelectionMode implements INamedIconOptions {
        FILLING(CIIcons.I_MS_FILLING),
        PRESSURE_CUTTING(CIIcons.I_MS_PRESSURE_CUTTING),
        SUPER_PRESSURE_CUTTING(CIIcons.I_MS_SUPER_PRESSURE_CUTTING);

        private final String translationKey;
        private final CIIcons icon;

        SelectionMode(CIIcons icon) {
            this.icon = icon;
            this.translationKey = "createindustrial.mechanical_spout.mode." + Lang.asId(name());
        }

        @Override
        public CIIcons getIcon() {
            return icon;
        }

        @Override
        public String getTranslationKey() {
            return translationKey;
        }
    }


}
