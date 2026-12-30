package net.createindustrialteam.createindustrial.data.recipe;

import com.simibubi.create.AllTags;
import com.simibubi.create.foundation.data.TagGen;
import net.createindustrialteam.createindustrial.CreateIndustrial;
import net.createindustrialteam.createindustrial.data.recipe.gen.SuperPressureCuttingRecipeGen;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.DataMapHooks;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.registries.datamaps.builtin.NeoForgeDataMaps;

import java.util.concurrent.CompletableFuture;

public final class CISuperPressureCuttingRecipeGen extends SuperPressureCuttingRecipeGen {
    GeneratedRecipe

        IRON_INGOTS = create("iron_ingots", b -> b.require(Tags.Fluids.WATER, 500)
            .require(Items.IRON_BLOCK)
            .output(Items.IRON_INGOT, 9)),

        DEOXIDIZING_COPPER = deoxidizingCopper();

    public CISuperPressureCuttingRecipeGen(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries, CreateIndustrial.MODID);
    }

    private GeneratedRecipe deoxidizingCopper() {
        for (Block block : DataMapHooks.INVERSE_OXIDIZABLES_DATAMAP.keySet()) {
            Block outputBlock = null;
            for (int i = 0; i < 4; i++) {
                Block current = DataMapHooks.getPreviousOxidizedStage(block);
                if (current == null) break;
                outputBlock = current;
            }
            if (outputBlock == null) break;
            Item item = outputBlock.asItem();
            create(block.asItem().toString(), b -> b.require(block.asItem())
                    .output(item));
        }

        return null;
    }
}
