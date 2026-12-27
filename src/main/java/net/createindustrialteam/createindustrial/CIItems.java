package net.createindustrialteam.createindustrial;

import com.simibubi.create.foundation.data.CreateRegistrate;
import net.createindustrialteam.createindustrial.items.WelderItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.apache.logging.log4j.core.appender.DefaultErrorHandler;

import static net.createindustrialteam.createindustrial.CreateIndustrial.MODID;

//!NOTICE!
// the items in creative menu appear in order they're registered in,
// so if steel is registered first it will show up first in the creative tab

public class CIItems {
    public static final CreateRegistrate REGISTRATE = CreateIndustrial.registrate();

    static {
        REGISTRATE.setCreativeTab(CICreativeModeTabs.CREATE_INDUSTRIAL_TAB);
    }

    public static final DeferredRegister.Items ITEMS =
            DeferredRegister.createItems(MODID);
    // Block items
    public static final DeferredItem<BlockItem> BLOCK_OF_ALUMINIUM =
            ITEMS.registerSimpleBlockItem("block_of_aluminium", CIBlocks.BLOCK_OF_ALUMINIUM);

    public static final DeferredItem<BlockItem> REINFORCED_CONCRETE =
            ITEMS.registerSimpleBlockItem("reinforced_concrete", CIBlocks.REINFORCED_CONCRETE);

    public static final DeferredItem<BlockItem> PLASTERED_REINFORCED_CONCRETE =
            ITEMS.registerSimpleBlockItem("plastered_reinforced_concrete", CIBlocks.PLASTERED_REINFORCED_CONCRETE);

    public static final DeferredItem<BlockItem> REINFORCED_CONCRETE_SLAB =
            ITEMS.registerSimpleBlockItem("reinforced_concrete_slab", CIBlocks.REINFORCED_CONCRETE_SLAB );

    public static final DeferredItem<BlockItem> REINFORCED_CONCRETE_WALL =
            ITEMS.registerSimpleBlockItem("reinforced_concrete_wall", CIBlocks.REINFORCED_CONCRETE_WALL );

    public static final DeferredItem<BlockItem> REINFORCED_CONCRETE_STAIRS =
            ITEMS.registerSimpleBlockItem("reinforced_concrete_stairs", CIBlocks.REINFORCED_CONCRETE_STAIRS );


    public static final DeferredItem<BlockItem> BLOCK_OF_STEEL =
            ITEMS.registerSimpleBlockItem("block_of_steel", CIBlocks.BLOCK_OF_STEEL);

    public static final DeferredItem<BlockItem> REFRACTORY_BRICKS =
            ITEMS.registerSimpleBlockItem("refractory_bricks", CIBlocks.REFRACTORY_BRICKS);

    public static final DeferredItem<BlockItem> BAUXITE_ORE =
            ITEMS.registerSimpleBlockItem("bauxite_ore", CIBlocks.BAUXITE_ORE);

    // regular items
    public static final DeferredItem<Item> FIREBRICK =
        ITEMS.registerSimpleItem("firebrick");

    public static final DeferredItem<Item> FIRECLAY =
            ITEMS.registerSimpleItem("fireclay");

    public static final DeferredItem<Item> STEEL_NUGGET =
            ITEMS.registerSimpleItem("steel_nugget");

    public static final DeferredItem<Item> STEEL_INGOT =
        ITEMS.registerSimpleItem("steel_ingot");

    public static final DeferredItem<Item> STEEL_PLATE =
            ITEMS.registerSimpleItem("steel_plate");

    public static final DeferredItem<Item> QUARTZITE_DUST =
        ITEMS.registerSimpleItem("quartzite_dust");

    public static final DeferredItem<Item> IMPURE_SILICON_DUST =
        ITEMS.registerSimpleItem("impure_silicon_dust");

    public static final DeferredItem<Item> PURE_SILICON_DUST =
        ITEMS.registerSimpleItem("pure_silicon_dust");

    public static final DeferredItem<Item> SILICON_WAFER =
            ITEMS.registerSimpleItem("silicon_wafer");

    public static final DeferredItem<Item> PRINTED_SILICON_WAFER =
            ITEMS.registerSimpleItem("printed_silicon_wafer");

    public static final DeferredItem<Item> SILICON_CHIP =
            ITEMS.registerSimpleItem("silicon_chip");

    public static final DeferredItem<Item> BAUXITE_POWDER =
            ITEMS.registerSimpleItem("bauxite_powder");

    public static final DeferredItem<Item> ALUMINIUM_NUGGET =
        ITEMS.registerSimpleItem("aluminium_nugget");


    public static final DeferredItem<Item> ALUMINIUM_INGOT =
            ITEMS.registerSimpleItem("aluminium_ingot");


    public static final DeferredItem<Item> SILICON_CRYSTAL =
            ITEMS.registerSimpleItem("silicon_crystal");


    public static final DeferredItem<BlockItem> LASER_ENGRAVER =
            ITEMS.registerSimpleBlockItem("laser_engraver", CIBlocks.LASER_ENGRAVER);


    public static final DeferredItem<Item> TERRA_MUSIC_DISC =
            ITEMS.register("terra_music_disc",
                    ()->new Item( new Item.Properties().rarity(Rarity.RARE).jukeboxPlayable(CIModSounds.TERRA_SONG_KEY).stacksTo(1)));

    public static final DeferredItem<BlockItem> BLAST_FURNACE_HATCH =
            ITEMS.registerSimpleBlockItem(CIBlocks.BLAST_FURNACE_HATCH);

    public static final DeferredItem<WelderItem> WELDER =
            ITEMS.register("welder", () -> new WelderItem(new Item.Properties().durability(256)));


    //Marker
    public static void register(IEventBus modEventBus){
        ITEMS.register(modEventBus);
    }
}


