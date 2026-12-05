package net.createindustrialteam.createindustrial;

import com.simibubi.create.foundation.data.CreateRegistrate;
import net.createindustrialteam.createindustrial.items.WelderItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import static net.createindustrialteam.createindustrial.CreateIndustrial.MODID;

public class CIItems {
    public static final CreateRegistrate REGISTRATE = CreateIndustrial.registrate();

    static {
        REGISTRATE.setCreativeTab(CICreativeModeTabs.CREATE_INDUSTRIAL_TAB);
    }

    public static final DeferredRegister.Items ITEMS =
            DeferredRegister.createItems(MODID);
    // Block items
    public static final DeferredItem<BlockItem> BLOCK_OF_ALUMINIUM_ITEM =
            ITEMS.registerSimpleBlockItem("block_of_aluminium", CIBlocks.BLOCK_OF_ALUMINIUM);

    public static final DeferredItem<BlockItem> KIRK_BLOCK =
            ITEMS.registerSimpleBlockItem("kirk_block", CIBlocks.KIRK_BLOCK);

    public static final DeferredItem<BlockItem> REINFORCED_CONCRETE =
            ITEMS.registerSimpleBlockItem("reinforced_concrete", CIBlocks.REINFORCED_CONCRETE);

    public static final DeferredItem<BlockItem> PLASTERED_REINFORCED_CONCRETE =
            ITEMS.registerSimpleBlockItem("plastered_reinforced_concrete", CIBlocks.PLASTERED_REINFORCED_CONCRETE);

    public static final DeferredItem<BlockItem> CONDENSING_MESH =
            ITEMS.registerSimpleBlockItem("condensing_mesh", CIBlocks.CONDENSING_MESH);

    public static final DeferredItem<BlockItem> BLOCK_OF_URANIUM =
            ITEMS.registerSimpleBlockItem("block_of_uranium", CIBlocks.BLOCK_OF_URANIUM);

    public static final DeferredItem<BlockItem> BLOCK_OF_PLUTONIUM =
            ITEMS.registerSimpleBlockItem("block_of_plutonium", CIBlocks.BLOCK_OF_PLUTONIUM);

    public static final DeferredItem<BlockItem> BLOCK_OF_CALIFORNIUM =
            ITEMS.registerSimpleBlockItem("block_of_californium", CIBlocks.BLOCK_OF_CALIFORNIUM);

    public static final DeferredItem<BlockItem> BLOCK_OF_STEEL =
            ITEMS.registerSimpleBlockItem("block_of_steel", CIBlocks.BLOCK_OF_STEEL);

    public static final DeferredItem<BlockItem> REFRACTORY_BRICKS =
            ITEMS.registerSimpleBlockItem("refractory_bricks", CIBlocks.REFRACTORY_BRICKS);

    public static final DeferredItem<BlockItem> REACTOR_FUEL_ROD_FRAME =
            ITEMS.registerSimpleBlockItem("reactor_fuel_rod_frame", CIBlocks.REACTOR_FUEL_ROD_FRAME);

    public static final DeferredItem<BlockItem> BAUXITE_ORE =
            ITEMS.registerSimpleBlockItem("bauxite_ore", CIBlocks.BAUXITE_ORE);

    public static final DeferredItem<BlockItem> ALUMINA_DUST =
            ITEMS.registerSimpleBlockItem("alumina_dust", CIBlocks.ALUMINA_DUST_LAYER);

    //public static final DeferredItem<BlockItem> LASER_ENGRAVER =
    //        ITEMS.registerSimpleBlockItem("laser_engraver", CIBlocks.LASER_ENGRAVER);

    // regular items
    public static final DeferredItem<Item> FIREBRICK =
        ITEMS.registerSimpleItem("firebrick");

    public static final DeferredItem<Item> BAUXITE_POWDER =
        ITEMS.registerSimpleItem("bauxite_powder");

    public static final DeferredItem<Item> STEEL_INGOT =
        ITEMS.registerSimpleItem("steel_ingot");

    public static final DeferredItem<Item> QUARTZITE_DUST =
        ITEMS.registerSimpleItem("quartzite_dust");

    public static final DeferredItem<Item> IMPURE_SILICON_DUST =
        ITEMS.registerSimpleItem("impure_silicon_dust");

    public static final DeferredItem<Item> PURE_SILICON_DUST =
        ITEMS.registerSimpleItem("pure_silicon_dust");

    public static final DeferredItem<Item> ALUMINIUM_NUGGET =
        ITEMS.registerSimpleItem("aluminium_nugget");

    public static final DeferredItem<WelderItem> WELDER =
            ITEMS.register("welder", () -> new WelderItem(new Item.Properties().durability(256)));

    public static final DeferredItem<Item> SILICON_WAFER =
    ITEMS.registerSimpleItem("silicon_wafer");

    public static final DeferredItem<Item> PRINTED_SILICON_WAFER =
    ITEMS.registerSimpleItem("printed_silicon_wafer");

    public static final DeferredItem<Item> PLUTONIUM_INGOT =
    ITEMS.registerSimpleItem("plutonium_ingot");

    public static final DeferredItem<Item> STEEL_PLATE =
    ITEMS.registerSimpleItem("steel_plate");

    public static final DeferredItem<Item> SILICON_CHIP =
    ITEMS.registerSimpleItem("silicon_chip");

    public static final DeferredItem<Item> FIRECLAY =
    ITEMS.registerSimpleItem("fireclay");

    public static final DeferredItem<BlockItem> BLAST_FURNACE_HATCH =
            ITEMS.registerSimpleBlockItem(CIBlocks.BLAST_FURNACE_HATCH);

    public static final DeferredItem<BlockItem> REINFORCED_CONCRETE_SLAB =
        ITEMS.registerSimpleBlockItem("reinforced_concrete_slab", CIBlocks.REINFORCED_CONCRETE_SLAB );

    public static final DeferredItem<BlockItem> REINFORCED_CONCRETE_WALL =
        ITEMS.registerSimpleBlockItem("reinforced_concrete_wall", CIBlocks.REINFORCED_CONCRETE_WALL );

    public static final DeferredItem<BlockItem> REINFORCED_CONCRETE_STAIRS =
        ITEMS.registerSimpleBlockItem("reinforced_concrete_stairs", CIBlocks.REINFORCED_CONCRETE_STAIRS );

    //Marker
    public static void register(IEventBus modEventBus){
        ITEMS.register(modEventBus);
    }
}


