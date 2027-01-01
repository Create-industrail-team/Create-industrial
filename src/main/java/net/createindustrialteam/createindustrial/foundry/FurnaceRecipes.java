package net.createindustrialteam.createindustrial.foundry;

import java.util.ArrayList;
import net.createindustrialteam.createindustrial.CIBlocks;
import net.createindustrialteam.createindustrial.CIItems;
import java.util.List;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Small, explicit melt-recipe registry. More metals/recipes can be added here. */
public final class FurnaceRecipes {
    public record MeltRecipe(Item input, MoltenMetal metal, int amountMb, int ticks, boolean reduction) {
        public int charges() { return Math.max(1,amountMb / FurnaceRules.INGOT_MB); }
        public int requiredTemperature() { return reduction ? Math.max(FurnaceRules.REDUCTION_C,metal.meltingPoint()) : metal.meltingPoint(); }
        public int slagMb() { return reduction ? charges()*FurnaceRules.SLAG_PER_INGOT_MB : 0; }
    }
    private static final List<MeltRecipe> MELTS = new ArrayList<>();

    static {

        // Changed iron to steel
        addOre(Items.RAW_IRON, MoltenMetal.STEEL, 1);
        add(Items.IRON_INGOT, MoltenMetal.STEEL);
        addBlock(Items.IRON_BLOCK, MoltenMetal.IRON);
        addOre(Items.RAW_IRON_BLOCK, MoltenMetal.IRON, 9);
        addNugget(Items.IRON_NUGGET, MoltenMetal.IRON);


        addOre(CIItems.QUARTZITE_DUST.asItem(), MoltenMetal.IMPURE_SILICON, 1);
        addOre(CIItems.BAUXITE_POWDER.get(), MoltenMetal.ALUMINA, 1);

        addOre(Items.RAW_COPPER, MoltenMetal.COPPER, 1);
        add(Items.COPPER_INGOT, MoltenMetal.COPPER);
        addBlock(Items.COPPER_BLOCK, MoltenMetal.COPPER);
        addOre(Items.RAW_COPPER_BLOCK, MoltenMetal.COPPER, 9);

        addOre(Items.RAW_GOLD, MoltenMetal.GOLD, 1);
        addBlock(Items.GOLD_BLOCK, MoltenMetal.GOLD);
        addOre(Items.RAW_GOLD_BLOCK, MoltenMetal.GOLD, 9);
        add(Items.GOLD_INGOT, MoltenMetal.GOLD);
        addNugget(Items.GOLD_NUGGET, MoltenMetal.GOLD);

        add(CIItems.STEEL_INGOT.get(), MoltenMetal.STEEL);
        addBlock(CIBlocks.BLOCK_OF_STEEL.get().asItem(), MoltenMetal.STEEL);

        addOre(com.simibubi.create.AllItems.RAW_ZINC.get(), MoltenMetal.ZINC, 1);
        add(com.simibubi.create.AllItems.ZINC_INGOT.get(), MoltenMetal.ZINC);
        addBlock(com.simibubi.create.AllBlocks.ZINC_BLOCK.get().asItem(), MoltenMetal.ZINC);
        addNugget(com.simibubi.create.AllItems.ZINC_NUGGET.get(), MoltenMetal.ZINC);




    }

    public static void add(Item item, MoltenMetal metal) {
        MELTS.add(new MeltRecipe(item, metal, FurnaceRules.INGOT_MB, FurnaceRules.PROCESS_TICKS, false));
    }
    private static void addNugget(Item item, MoltenMetal metal) {
        MELTS.add(new MeltRecipe(item, metal, FurnaceRules.INGOT_MB / 9, FurnaceRules.PROCESS_TICKS, false));
    }
    private static void addBlock(Item item, MoltenMetal metal) {
        MELTS.add(new MeltRecipe(item, metal, FurnaceRules.INGOT_MB * 9, FurnaceRules.MAX_PROCESS_TICKS, false));
    }
    private static void addOre(Item item, MoltenMetal metal, int units) {
        MELTS.add(new MeltRecipe(item,metal,FurnaceRules.INGOT_MB*units,FurnaceRules.PROCESS_TICKS*units,false ));
    }

    public static MeltRecipe find(ItemStack input) {
        if (input.isEmpty()) return null;
        for (MeltRecipe recipe : MELTS) if (input.is(recipe.input())) return recipe;
        return null;
    }

    private FurnaceRecipes() {}
}
