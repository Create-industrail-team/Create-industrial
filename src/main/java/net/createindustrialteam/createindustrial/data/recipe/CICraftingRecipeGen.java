package net.createindustrialteam.createindustrial.data.recipe;

import java.util.concurrent.CompletableFuture;
import java.util.function.UnaryOperator;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllItems;
import net.createindustrialteam.createindustrial.CIBlocks;
import net.createindustrialteam.createindustrial.CIItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Blocks;

@SuppressWarnings("unused")
public class CICraftingRecipeGen extends CIRecipeProvider {


    private final GeneratedRecipe welder = builder(CIItems.WELDER)
            .unlockedBy(AllItems.BRASS_INGOT.get())
            .shaped(recipe -> recipe
                    .define('L', Items.LAVA_BUCKET)
                    .define('B', AllItems.BRASS_SHEET)
                    .define('I', Items.IRON_NUGGET)
                    .define('P', AllItems.STURDY_SHEET)
                    .pattern("IP ")
                    .pattern("BLB")
                    .pattern(" B "));

    private final GeneratedRecipe mechanical_spout = builder(CIItems.MECHANICAL_SPOUT)
            .unlockedBy(AllBlocks.SPOUT.get())
            .shaped(recipe -> recipe
                    .define('L', CIBlocks.BLOCK_OF_STEEL)
                    .define('B', AllBlocks.SPOUT)
                    .define('P', AllBlocks.COGWHEEL)
                    .pattern(" P ")
                    .pattern(" L ")
                    .pattern(" B "));

    private final GeneratedRecipe blast_furnace_hatch = builder(CIItems.BLAST_FURNACE_HATCH)
            .unlockedBy(AllItems.BRASS_INGOT.get())
            .shaped(recipe -> recipe
                    .define('B', CIBlocks.REFRACTORY_BRICKS)
                    .pattern("BBB")
                    .pattern("B B")
                    .pattern("BBB"));


    private final GeneratedRecipe solarPanel = builder(CIBlocks.SOLAR_PANEL.get())
            .returns(2)
            .unlockedBy(CIItems.SILICON_CHIP.get())
            .shaped(recipe -> recipe
                    .define('C', CIItems.SILICON_CHIP.get())
                    .define('G', Blocks.GLASS)
                    .define('A', CIItems.ALUMINIUM_INGOT.get())
                    .pattern("GGG")
                    .pattern("CCC")
                    .pattern("AAA"))
            ;

    private final GeneratedRecipe laserEngraver = builder(CIBlocks.LASER_ENGRAVER.get())
            .unlockedBy(CIItems.SILICON_CHIP.get())
            .shaped(recipe -> recipe
                    .define('P', AllItems.PRECISION_MECHANISM)
                    .define('C', Blocks.GLASS)
                    .define('G', CIItems.ALUMINIUM_SHEET.get())
                    .define('S', CIItems.STEEL_NUGGET.get())
                    .pattern("GSG")
                    .pattern("CPC")
                    .pattern("GSG"));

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
