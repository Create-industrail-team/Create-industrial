package net.createindustrialteam.createindustrial.data.recipe.gen;

import com.simibubi.create.api.data.recipe.StandardProcessingRecipeGen;
import com.simibubi.create.foundation.recipe.IRecipeTypeInfo;
import net.createindustrialteam.createindustrial.CIRecipeTypes;
import net.createindustrialteam.createindustrial.blocks.mechanical_spout.recipe.PressureCuttingRecipe;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;

import java.util.concurrent.CompletableFuture;

public class PressureCuttingRecipeGen extends StandardProcessingRecipeGen<PressureCuttingRecipe> {
    protected PressureCuttingRecipeGen(PackOutput output, CompletableFuture<HolderLookup.Provider> registries, String defaultNamespace) {
        super(output, registries, defaultNamespace);
    }

    @Override
    protected IRecipeTypeInfo getRecipeType() {
        return CIRecipeTypes.PRESSURE_CUTTING;
    }


}
