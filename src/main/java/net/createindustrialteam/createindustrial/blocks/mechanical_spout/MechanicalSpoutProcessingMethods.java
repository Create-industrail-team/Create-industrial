package net.createindustrialteam.createindustrial.blocks.mechanical_spout;

import com.simibubi.create.content.fluids.spout.FillingBySpout;
import com.simibubi.create.content.processing.sequenced.SequencedAssemblyRecipe;
import net.createindustrialteam.createindustrial.CIRecipeTypes;
import net.createindustrialteam.createindustrial.blocks.mechanical_spout.MechanicalSpoutBehaviour.Mode;
import net.createindustrialteam.createindustrial.blocks.mechanical_spout.recipe.PressureCuttingRecipe;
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

public class MechanicalSpoutProcessingMethods {

    public static boolean canItemBeProcessed(Level world, ItemStack stack, Mode mode) {
        return switch (mode) {
            case FILLING -> FillingBySpout.canItemBeFilled(world, stack);
            case HIGH_PRESSURE_CUTTING -> canItemBePressureCut(world, stack);
            case SUPER_HIGH_PRESSURE_CUTTING -> false;
        };
    }
    
    public static int getRequiredAmountForItem(Level world, ItemStack stack, FluidStack availableFluid, Mode mode) {
        return switch(mode) {
            case FILLING -> FillingBySpout.getRequiredAmountForItem(world, stack, availableFluid);
            case HIGH_PRESSURE_CUTTING -> getRequiredAmountForItem(world, stack, availableFluid);
            case SUPER_HIGH_PRESSURE_CUTTING -> -1;
        };
    }
    
    public static ItemStack processItem(Level level, int requiredAmount, ItemStack stack, FluidStack availableFluid, Mode mode) {
        return switch(mode) {
            case FILLING -> FillingBySpout.fillItem(level, requiredAmount, stack, availableFluid);
            case HIGH_PRESSURE_CUTTING -> pressureCutItem(level, requiredAmount, stack, availableFluid);
            case SUPER_HIGH_PRESSURE_CUTTING -> null;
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

    private static int getRequiredAmountForItem(Level world, ItemStack stack, FluidStack availableFluid) {
        SingleRecipeInput input = new SingleRecipeInput(stack);

        Optional<RecipeHolder<PressureCuttingRecipe>> assemblyRecipe = SequencedAssemblyRecipe.getRecipe(world, input,
                CIRecipeTypes.PRESSURE_CUTTING.getType(), PressureCuttingRecipe.class, matchItemAndFluid(world, availableFluid, input));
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
                        matchItemAndFluid(level, availableFluid, input))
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

    private static Predicate<RecipeHolder<PressureCuttingRecipe>> matchItemAndFluid(Level world, FluidStack availableFluid, SingleRecipeInput input) {
        return r -> r.value().matches(input, world) && r.value().getRequiredFluid()
                .test(availableFluid);
    }
}
