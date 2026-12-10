package net.createindustrialteam.createindustrial.data.recipe;

import net.createindustrialteam.createindustrial.data.recipe.CIRecipeProvider.I;
import net.createindustrialteam.createindustrial.CIItems;
import net.createindustrialteam.createindustrial.CreateIndustrial;
import net.createindustrialteam.createindustrial.data.recipe.gen.EngravingRecipeGen;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;

import java.util.concurrent.CompletableFuture;

public final class CIEngravingRecipeGen extends EngravingRecipeGen {

    GeneratedRecipe
            PRINTED_SILICON_WAFER = create("printed_silicon",
            b -> b.require(CIItems.SILICON_WAFER)
                    .output(I.printedSiliconWafer()));
    GeneratedRecipe
            TERRA_MUSIC_DISC = create("terradisc",
            b -> b.require(CIItems.STEEL_PLATE)
                    .output(CIItems.TERRA_MUSIC_DISC));
    public CIEngravingRecipeGen(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries, CreateIndustrial.MODID);
    }
}
