package net.createindustrialteam.createindustrial.data.recipe;

import net.createindustrialteam.createindustrial.CreateIndustrial;
import net.createindustrialteam.createindustrial.data.recipe.gen.SuperPressureCuttingRecipeGen;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.common.Tags;

import java.util.concurrent.CompletableFuture;

public final class CISuperPressureCuttingRecipeGen extends SuperPressureCuttingRecipeGen {
    GeneratedRecipe

        IRON_INGOTS = create("iron_ingots", b -> b.require(Tags.Fluids.WATER, 500)
            .require(Items.IRON_BLOCK)
            .output(Items.IRON_INGOT, 9));

    public CISuperPressureCuttingRecipeGen(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries, CreateIndustrial.MODID);
    }
}
