package net.createindustrialteam.createindustrial.data.recipe;

import java.util.concurrent.CompletableFuture;
import java.util.function.UnaryOperator;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllItems;
import net.createindustrialteam.createindustrial.CIBlocks;
import net.createindustrialteam.createindustrial.CIItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeBuilder;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.SmeltingRecipe;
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
            .unlockedBy(CIItems.REFRACTORY_BRICKS.get())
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
                    .define('B', CIItems.FIREBRICK)
                    .pattern("BBB")
                    .pattern("B B")
                    .pattern("BBB"));

    //Steel family

    private final GeneratedRecipe STEEL_NUGGET = builder(CIItems.STEEL_NUGGET)
            .unlockedBy(CIItems.STEEL_INGOT.get())
            .returns(9)
            .shapeless(recipe -> recipe.requires(CIItems.STEEL_INGOT));

    private final GeneratedRecipe STEEL_INGOT_FROM_BLOCK = builder(CIItems.STEEL_INGOT)
            .unlockedBy(CIItems.STEEL_INGOT.get())
            .returns(9)
            .shapeless(recipe -> recipe.requires(CIBlocks.BLOCK_OF_STEEL));



    private final GeneratedRecipe FIRECLAY = builder(CIItems.FIRECLAY)
            .unlockedBy(CIItems.FIRECLAY_BALL.get())
            .shaped(recipe -> recipe
                    .define('B', CIItems.FIRECLAY_BALL)
                    .pattern("BB")
                    .pattern("BB"));

    private final GeneratedRecipe STEEL_BLOCK = builder(CIItems.BLOCK_OF_STEEL)
            .unlockedBy(CIItems.STEEL_INGOT.get())
            .shaped(recipe -> recipe
                    .define('B', CIItems.STEEL_INGOT)
                    .pattern("BBB")
                    .pattern("BBB")
                    .pattern("BBB"));


    private final GeneratedRecipe STEEL_INGOT_FROM_NUGGETS = builder(CIItems.STEEL_INGOT)
            .unlockedBy(CIItems.STEEL_INGOT.get())
            .shaped(recipe -> recipe
                    .define('B', CIItems.STEEL_NUGGET)
                    .pattern("BBB")
                    .pattern("BBB")
                    .pattern("BBB"));

    //Aluminium family

    private final GeneratedRecipe ALUMINIUM_NUGGET = builder(CIItems.ALUMINIUM_NUGGET)
            .unlockedBy(CIItems.ALUMINIUM_INGOT.get())
            .returns(9)
            .shapeless(recipe -> recipe.requires(CIItems.ALUMINIUM_INGOT));

    private final GeneratedRecipe ALUMINIUM_INGOT_FROM_BLOCK = builder(CIItems.ALUMINIUM_INGOT)
            .unlockedBy(CIItems.ALUMINIUM_INGOT.get())
            .returns(9)
            .shapeless(recipe -> recipe.requires(CIBlocks.BLOCK_OF_ALUMINIUM));


    private final GeneratedRecipe aluminium_block = builder(CIItems.BLOCK_OF_ALUMINIUM)
            .unlockedBy(CIItems.ALUMINIUM_INGOT.get())
            .shaped(recipe -> recipe
                    .define('B', CIItems.ALUMINIUM_INGOT)
                    .pattern("BBB")
                    .pattern("BBB")
                    .pattern("BBB"));


    private final GeneratedRecipe aluminium_ingot_from_nuggets = builder(CIItems.ALUMINIUM_INGOT)
            .unlockedBy(CIItems.ALUMINIUM_INGOT.get())
            .shaped(recipe -> recipe
                    .define('B', CIItems.ALUMINIUM_NUGGET)
                    .pattern("BBB")
                    .pattern("BBB")
                    .pattern("BBB"));

    // Stairs slabs ect family

    private final GeneratedRecipe reinforced_concrete_stairs = builder(CIBlocks.REINFORCED_CONCRETE_STAIRS.get())
            .returns(2)
            .unlockedBy(CIItems.REINFORCED_CONCRETE.get())
            .shaped(recipe -> recipe
                    .define('C', CIItems.REINFORCED_CONCRETE.get())
                    .pattern("C  ")
                    .pattern("CC ")
                    .pattern("CCC"));

    private final GeneratedRecipe reinforced_concrete_slab = builder(CIBlocks.REINFORCED_CONCRETE_SLAB.get())
            .returns(2)
            .unlockedBy(CIItems.REINFORCED_CONCRETE.get())
            .shaped(recipe -> recipe
                    .define('C', CIItems.REINFORCED_CONCRETE.get())
                    .pattern("CCC"));


    private final GeneratedRecipe reinforced_concrete_wall = builder(CIBlocks.REINFORCED_CONCRETE_WALL.get())
            .returns(2)
            .unlockedBy(CIItems.REINFORCED_CONCRETE.get())
            .shaped(recipe -> recipe
                    .define('C', CIItems.REINFORCED_CONCRETE.get())
                    .pattern("CCC")
                    .pattern("CCC")
            );




    // idk what family

    private final GeneratedRecipe solarPanel = builder(CIBlocks.SOLAR_PANEL.get())
            .returns(2)
            .unlockedBy(CIItems.SILICON_CHIP.get())
            .shaped(recipe -> recipe
                    .define('C', CIItems.SILICON_CHIP.get())
                    .define('G', Blocks.GLASS)
                    .define('A', CIItems.ALUMINIUM_SHEET.get())
                    .pattern("GGG")
                    .pattern("CCC")
                    .pattern("AAA"))
            ;

    private final GeneratedRecipe solarPanelOutput = builder(CIBlocks.SOLAR_PANEL_OUTPUT.get())
            .unlockedBy(CIItems.SILICON_CHIP.get())
            .shaped(recipe -> recipe
                    .define('O', AllBlocks.SHAFT)
                    .define('S', CIItems.SILICON_CHIP.get())
                    .define('C', Items.COPPER_INGOT)
                    .define('G', AllBlocks.ANDESITE_CASING)
                    .define('A', CIItems.ALUMINIUM_SHEET.get())
                    .pattern("AOA")
                    .pattern("CSC")
                    .pattern(" G "))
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

    // SMELTING

    /*
    TODO: figure out this

    private final GeneratedRecipe smeltingTest = builder(CIItems.FIREBRICK.get())
            .unlockedBy(CIItems.FIRECLAY_BALL.get())
            .smelting(recipe -> recipe); */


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
