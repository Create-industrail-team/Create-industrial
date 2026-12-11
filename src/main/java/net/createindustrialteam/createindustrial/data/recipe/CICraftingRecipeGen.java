package net.createindustrialteam.createindustrial.data.recipe;

import net.createindustrialteam.createindustrial.CIBlocks;
import net.createindustrialteam.createindustrial.CIItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Blocks;

import java.util.concurrent.CompletableFuture;
import java.util.function.UnaryOperator;

import static com.simibubi.create.content.trains.track.TrackBlockOutline.result;

@SuppressWarnings("unused")
public class CICraftingRecipeGen extends CIRecipeProvider {

    // ========================================================================================================== Shaped

    //TODO: REPLACE LASER_ENGRAVER WITH SOLAR PANEL ONCE BANANAMAN COMMITS


    GeneratedRecipe SOLAR_PANEL = builder(CIBlocks.LASER_ENGRAVER.get())
            .unlockedBy(CIItems.SILICON_CHIP.get())
            .shaped(b -> b
                    .define('C', CIItems.SILICON_CHIP.get())
                    .define('G', Blocks.GLASS)
                    .define('A', CIItems.ALUMINIUM_INGOT.get())
                    .pattern("GGG")
                    .pattern("CCC")
                    .pattern("AAA"));

    GeneratedRecipe LASER_ENGRAVER = builder(CIBlocks.LASER_ENGRAVER.get())
            .unlockedBy(CIItems.SILICON_CHIP.get())
            .shaped(b -> b
                    .define('R', CIItems.SILICON_CHIP.get())
                    .define('C', Blocks.GLASS)
                    .define('G', CIItems.ALUMINIUM_INGOT.get())
                    .define('S', CIItems.STEEL_NUGGET)
                    .pattern("GGG")
                    .pattern("CCC")
                    .pattern("AAA"));

    // ======================================================================================================= Shapeless

    /*
    GeneratedRecipe EXAMPLE_SHAPELESS = builder(CIItems.SOME_ITEM.get())
            .unlockedBy(CIBlocks.SOME_BLOCK.get())
            .shapeless(b -> b
                    .requires(CIItems.INGREDIENT_ONE.get())
                    .requires(Blocks.IRON_BLOCK));
    */

    // =================================================================================================================

    protected GeneratedRecipeBuilder builder(ItemLike result) {
        return new GeneratedRecipeBuilder(result);
    }

    protected class GeneratedRecipeBuilder extends GeneratedRecipeBuilderBase<GeneratedRecipeBuilder> {
        public GeneratedRecipeBuilder(ItemLike result) {
            super(result);
        }

        protected GeneratedRecipe shaped(UnaryOperator<ShapedRecipeBuilder> operator) {
            return register(consumer -> {
                ShapedRecipeBuilder builder = operator.apply(ShapedRecipeBuilder.shaped(category, result, amount));

                if (trigger != null) {
                    builder.unlockedBy("criterion", trigger);
                }

                builder.save(consumer, createLocation("shaped"));
            });
        }

        protected GeneratedRecipe shapeless(UnaryOperator<ShapelessRecipeBuilder> operator) {
            return register(consumer -> {
                ShapelessRecipeBuilder builder = operator.apply(ShapelessRecipeBuilder.shapeless(category, result, amount));

                if (trigger != null) {
                    builder.unlockedBy("criterion", trigger);
                }

                builder.save(consumer, createLocation("shapeless"));
            });
        }
    }

    public CICraftingRecipeGen(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }
}
