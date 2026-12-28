package net.createindustrialteam.createindustrial.blocks.mechanical_spout;

import com.simibubi.create.content.fluids.spout.FillingBySpout;
import com.simibubi.create.content.processing.sequenced.SequencedAssemblyRecipe;
import net.createindustrialteam.createindustrial.CIRecipeTypes;
import net.createindustrialteam.createindustrial.blocks.mechanical_spout.MechanicalSpoutBehaviour.Mode;
import net.createindustrialteam.createindustrial.blocks.mechanical_spout.recipe.PressureCuttingRecipe;
import net.createindustrialteam.createindustrial.blocks.mechanical_spout.recipe.SuperPressureCuttingRecipe;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

import static net.createindustrialteam.createindustrial.blocks.mechanical_spout.MechanicalSpoutBehaviour.*;

public class MechanicalSpoutProcessingMethods {

    public static int getProcessingTime(float kineticSpeed, Mode mode) {
        return switch (mode) {
            case FILLING -> FILLING_TIME - (int)Math.ceil(Math.abs(kineticSpeed) * 0.1f);
            case HIGH_PRESSURE_CUTTING -> PRESSURE_CUTTING_TIME - (int)Math.ceil(Math.abs(kineticSpeed) * 0.1f);
            case SUPER_HIGH_PRESSURE_CUTTING -> SUPER_PRESSURE_CUTTING_TIME - (int)Math.ceil(Math.abs(kineticSpeed) * 0.1f);
        };
    }

    public static boolean canItemBeProcessed(Level world, ItemStack stack, Mode mode) {
        return switch (mode) {
            case FILLING -> FillingBySpout.canItemBeFilled(world, stack);
            case HIGH_PRESSURE_CUTTING -> canItemBePressureCut(world, stack);
            case SUPER_HIGH_PRESSURE_CUTTING -> canItemBeSuperPressureCut(world, stack);
        };
    }
    
    public static int getRequiredAmountForItem(Level world, ItemStack stack, FluidStack availableFluid, Mode mode) {
        return switch(mode) {
            case FILLING -> FillingBySpout.getRequiredAmountForItem(world, stack, availableFluid);
            case HIGH_PRESSURE_CUTTING -> getRequiredAmountForPressureCutItem(world, stack, availableFluid);
            case SUPER_HIGH_PRESSURE_CUTTING -> getRequiredAmountForSuperPressureCutItem(world, stack, availableFluid);
        };
    }
    
    public static ItemStack processItem(Level level, int requiredAmount, ItemStack stack, FluidStack availableFluid, Mode mode) {
        return switch(mode) {
            case FILLING -> FillingBySpout.fillItem(level, requiredAmount, stack, availableFluid);
            case HIGH_PRESSURE_CUTTING -> pressureCutItem(level, requiredAmount, stack, availableFluid);
            case SUPER_HIGH_PRESSURE_CUTTING -> superPressureCutItem(level, requiredAmount, stack, availableFluid);
        };
    }

    private static boolean canItemBePressureCut(Level world, ItemStack stack) {
        SingleRecipeInput input = new SingleRecipeInput(stack);

        Optional<RecipeHolder<PressureCuttingRecipe>> assemblyRecipe =
                SequencedAssemblyRecipe.getRecipe(world, input, CIRecipeTypes.PRESSURE_CUTTING.getType(), PressureCuttingRecipe.class);
        if (assemblyRecipe.isPresent())
            return true;

        if (CIRecipeTypes.PRESSURE_CUTTING.find(input, world)
                .isPresent())
            return true;
        return false;
    }

    private static int getRequiredAmountForPressureCutItem(Level world, ItemStack stack, FluidStack availableFluid) {
        SingleRecipeInput input = new SingleRecipeInput(stack);

        Optional<RecipeHolder<PressureCuttingRecipe>> assemblyRecipe = SequencedAssemblyRecipe.getRecipe(world, input,
                CIRecipeTypes.PRESSURE_CUTTING.getType(), PressureCuttingRecipe.class, matchItemAndFluidPressureCut(world, availableFluid, input));
        if (assemblyRecipe.isPresent()) {
            SizedFluidIngredient requiredFluid = assemblyRecipe.get().value()
                    .getRequiredFluid();
            if (requiredFluid.ingredient().test(availableFluid))
                return requiredFluid.amount();
        }

        for (RecipeHolder<Recipe<SingleRecipeInput>> recipe : world.getRecipeManager()
                .getRecipesFor(CIRecipeTypes.PRESSURE_CUTTING.getType(), input, world)) {
            PressureCuttingRecipe pressureCuttingRecipe = (PressureCuttingRecipe) recipe.value();
            SizedFluidIngredient requiredFluid = pressureCuttingRecipe.getRequiredFluid();
            if (requiredFluid.ingredient().test(availableFluid))
                return requiredFluid.amount();
        }

        return -1;
    }

    private static ItemStack pressureCutItem(Level level, int requiredAmount, ItemStack stack, FluidStack availableFluid) {
        FluidStack toCut = availableFluid.copy();
        toCut.setAmount(requiredAmount);

        SingleRecipeInput input = new SingleRecipeInput(stack);

        RecipeHolder<PressureCuttingRecipe> pressureCuttingRecipe = SequencedAssemblyRecipe
                .getRecipe(level, input, CIRecipeTypes.PRESSURE_CUTTING.getType(), PressureCuttingRecipe.class,
                        matchItemAndFluidPressureCut(level, availableFluid, input))
                .filter(fr -> fr.value().getRequiredFluid()
                        .test(toCut))
                .orElseGet(() -> {
                    for (RecipeHolder<Recipe<SingleRecipeInput>> recipe : level.getRecipeManager()
                            .getRecipesFor(CIRecipeTypes.PRESSURE_CUTTING.getType(), input, level)) {
                        PressureCuttingRecipe pcr = (PressureCuttingRecipe) recipe.value();
                        SizedFluidIngredient requiredFluid = pcr.getRequiredFluid();
                        if (requiredFluid.test(toCut))
                            return new RecipeHolder<>(recipe.id(), pcr);
                    }
                    return null;
                });

        if (pressureCuttingRecipe != null) {
            List<ItemStack> results = pressureCuttingRecipe.value().rollResults(level.random);
            availableFluid.shrink(requiredAmount);
            stack.shrink(1);
            return results.isEmpty() ? ItemStack.EMPTY : results.get(0);
        }

        return ItemStack.EMPTY;
    }

    private static boolean canItemBeSuperPressureCut(Level world, ItemStack stack) {
        SingleRecipeInput input = new SingleRecipeInput(stack);

        Optional<RecipeHolder<SuperPressureCuttingRecipe>> assemblyRecipe =
                SequencedAssemblyRecipe.getRecipe(world, input, CIRecipeTypes.SUPER_PRESSURE_CUTTING.getType(), SuperPressureCuttingRecipe.class);
        if (assemblyRecipe.isPresent())
            return true;

        if (CIRecipeTypes.SUPER_PRESSURE_CUTTING.find(input, world)
                .isPresent())
            return true;
        return false;
    }

    private static int getRequiredAmountForSuperPressureCutItem(Level world, ItemStack stack, FluidStack availableFluid) {
        SingleRecipeInput input = new SingleRecipeInput(stack);

        Optional<RecipeHolder<SuperPressureCuttingRecipe>> assemblyRecipe = SequencedAssemblyRecipe.getRecipe(world, input,
                CIRecipeTypes.SUPER_PRESSURE_CUTTING.getType(), SuperPressureCuttingRecipe.class, matchItemAndFluidSuperPressureCut(world, availableFluid, input));
        if (assemblyRecipe.isPresent()) {
            SizedFluidIngredient requiredFluid = assemblyRecipe.get().value()
                    .getRequiredFluid();
            if (requiredFluid.ingredient().test(availableFluid))
                return requiredFluid.amount();
        }

        for (RecipeHolder<Recipe<SingleRecipeInput>> recipe : world.getRecipeManager()
                .getRecipesFor(CIRecipeTypes.SUPER_PRESSURE_CUTTING.getType(), input, world)) {
            SuperPressureCuttingRecipe superPressureCuttingRecipe = (SuperPressureCuttingRecipe) recipe.value();
            SizedFluidIngredient requiredFluid = superPressureCuttingRecipe.getRequiredFluid();
            if (requiredFluid.ingredient().test(availableFluid))
                return requiredFluid.amount();
        }

        return -1;
    }

    private static ItemStack superPressureCutItem(Level level, int requiredAmount, ItemStack stack, FluidStack availableFluid) {
        FluidStack toCut = availableFluid.copy();
        toCut.setAmount(requiredAmount);

        SingleRecipeInput input = new SingleRecipeInput(stack);

        RecipeHolder<SuperPressureCuttingRecipe> superPressureCuttingRecipe = SequencedAssemblyRecipe
                .getRecipe(level, input, CIRecipeTypes.SUPER_PRESSURE_CUTTING.getType(), SuperPressureCuttingRecipe.class,
                        matchItemAndFluidSuperPressureCut(level, availableFluid, input))
                .filter(fr -> fr.value().getRequiredFluid()
                        .test(toCut))
                .orElseGet(() -> {
                    for (RecipeHolder<Recipe<SingleRecipeInput>> recipe : level.getRecipeManager()
                            .getRecipesFor(CIRecipeTypes.SUPER_PRESSURE_CUTTING.getType(), input, level)) {
                        SuperPressureCuttingRecipe spcr = (SuperPressureCuttingRecipe) recipe.value();
                        SizedFluidIngredient requiredFluid = spcr.getRequiredFluid();
                        if (requiredFluid.test(toCut))
                            return new RecipeHolder<>(recipe.id(), spcr);
                    }
                    return null;
                });

        if (superPressureCuttingRecipe != null) {
            List<ItemStack> results = superPressureCuttingRecipe.value().rollResults(level.random);
            availableFluid.shrink(requiredAmount);
            stack.shrink(1);
            return results.isEmpty() ? ItemStack.EMPTY : results.get(0);
        }

        return ItemStack.EMPTY;
    }

    private static Predicate<RecipeHolder<PressureCuttingRecipe>> matchItemAndFluidPressureCut(Level world, FluidStack availableFluid, SingleRecipeInput input) {
        return r -> r.value().matches(input, world) && r.value().getRequiredFluid()
                .test(availableFluid);
    }

    private static Predicate<RecipeHolder<SuperPressureCuttingRecipe>> matchItemAndFluidSuperPressureCut(Level world, FluidStack availableFluid, SingleRecipeInput input) {
        return r -> r.value().matches(input, world) && r.value().getRequiredFluid()
                .test(availableFluid);
    }
}
