package net.createindustrialteam.createindustrial.data.recipe;

import net.createindustrialteam.createindustrial.CIItems;
import net.createindustrialteam.createindustrial.CreateIndustrial;
import net.createindustrialteam.createindustrial.data.recipe.gen.PressureCuttingRecipeGen;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.common.Tags;

import java.util.concurrent.CompletableFuture;

public final class CIPressureCuttingRecipeGen extends PressureCuttingRecipeGen {

    GeneratedRecipe

        TEST = create("cobblestone", b -> b.require(Tags.Fluids.WATER, 500)
            .require(Items.STONE)
            .output(Items.COBBLESTONE)),
        SILICON_CHIP = create("silicon_chip", b -> b.require(Tags.Fluids.WATER, 500)
            .require(CIItems.PRINTED_SILICON_WAFER)
            .output(CIItems.SILICON_CHIP, 8));

    public CIPressureCuttingRecipeGen(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries, CreateIndustrial.MODID);
    }
}
