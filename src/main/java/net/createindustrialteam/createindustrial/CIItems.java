package net.createindustrialteam.createindustrial;

import com.jcraft.jorbis.Block;
import com.simibubi.create.foundation.data.CreateRegistrate;
import net.createindustrialteam.createindustrial.items.WelderItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import static net.createindustrialteam.createindustrial.CreateIndustrial.MODID;

public class CIItems {

    public static final DeferredRegister.Items ITEMS =
            DeferredRegister.createItems(MODID);

    public static final DeferredItem<BlockItem> FIRECLAY =
            ITEMS.registerSimpleBlockItem("fireclay", CIBlocks.FIRECLAY);

    public static final DeferredItem<BlockItem> BLOCK_OF_ALUMINIUM =
            ITEMS.registerSimpleBlockItem("block_of_aluminium", CIBlocks.BLOCK_OF_ALUMINIUM);

    public static final DeferredItem<BlockItem> REINFORCED_CONCRETE =
            ITEMS.registerSimpleBlockItem("reinforced_concrete", CIBlocks.REINFORCED_CONCRETE);

    public static final DeferredItem<BlockItem> PLASTERED_REINFORCED_CONCRETE =
            ITEMS.registerSimpleBlockItem("plastered_reinforced_concrete", CIBlocks.PLASTERED_REINFORCED_CONCRETE);

    public static final DeferredItem<BlockItem> REINFORCED_CONCRETE_SLAB =
            ITEMS.registerSimpleBlockItem("reinforced_concrete_slab", CIBlocks.REINFORCED_CONCRETE_SLAB);

    public static final DeferredItem<BlockItem> REINFORCED_CONCRETE_WALL =
            ITEMS.registerSimpleBlockItem("reinforced_concrete_wall", CIBlocks.REINFORCED_CONCRETE_WALL);

    public static final DeferredItem<BlockItem> REINFORCED_CONCRETE_STAIRS =
            ITEMS.registerSimpleBlockItem("reinforced_concrete_stairs", CIBlocks.REINFORCED_CONCRETE_STAIRS);

    public static final DeferredItem<BlockItem> BLOCK_OF_STEEL =
            ITEMS.registerSimpleBlockItem("block_of_steel", CIBlocks.BLOCK_OF_STEEL);

    public static final DeferredItem<BlockItem> REFRACTORY_BRICKS =
            ITEMS.registerSimpleBlockItem("refractory_bricks", CIBlocks.REFRACTORY_BRICKS);

    public static final DeferredItem<BlockItem> BAUXITE_ORE =
            ITEMS.registerSimpleBlockItem("bauxite_ore", CIBlocks.BAUXITE_ORE);

    public static final DeferredItem<BlockItem> SOLAR_PANEL =
            ITEMS.registerSimpleBlockItem(CIBlocks.SOLAR_PANEL);
    public static final DeferredItem<BlockItem> SOLAR_PANEL_OUTPUT =
            ITEMS.registerSimpleBlockItem(CIBlocks.SOLAR_PANEL_OUTPUT);
    public static final DeferredItem<BlockItem> INDUSTRIAL_WINDMILL_BEARING =
            ITEMS.registerSimpleBlockItem(CIBlocks.INDUSTRIAL_WINDMILL_BEARING);
    public static final DeferredItem<BlockItem> INDUSTRIAL_SAIL =
            ITEMS.registerSimpleBlockItem(CIBlocks.INDUSTRIAL_SAIL);

    //TODO: optimise this shi with like a state or smth idk
    //public static final DeferredItem<BlockItem> LOGIC_GATE = ITEMS.registerSimpleBlockItem(CIBlocks.LOGIC_GATE);

    public static final DeferredItem<BlockItem> LOGIC_GATE_AND =
            ITEMS.registerSimpleBlockItem(CIBlocks.LOGIC_GATE_AND);
    public static final DeferredItem<BlockItem> LOGIC_GATE_OR =
            ITEMS.registerSimpleBlockItem(CIBlocks.LOGIC_GATE_OR);
    public static final DeferredItem<BlockItem> LOGIC_GATE_XOR =
            ITEMS.registerSimpleBlockItem(CIBlocks.LOGIC_GATE_XOR);
    public static final DeferredItem<BlockItem> LOGIC_GATE_NOT =
            ITEMS.registerSimpleBlockItem(CIBlocks.LOGIC_GATE_NOT);
    public static final DeferredItem<BlockItem> LOGIC_GATE_NAND =
            ITEMS.registerSimpleBlockItem(CIBlocks.LOGIC_GATE_NAND);
    public static final DeferredItem<BlockItem> LOGIC_GATE_NOR =
            ITEMS.registerSimpleBlockItem(CIBlocks.LOGIC_GATE_NOR);
    public static final DeferredItem<BlockItem> LOGIC_GATE_XNOR =
            ITEMS.registerSimpleBlockItem(CIBlocks.LOGIC_GATE_XNOR);

    public static final DeferredItem<Item> ALUMINIUM_SHEET =
            ITEMS.registerSimpleItem("aluminium_sheet");

    public static final DeferredItem<Item> FIRECLAY_BALL =
            ITEMS.registerSimpleItem("fireclay_ball");

    public static final DeferredItem<Item> FIREBRICK =
            ITEMS.registerSimpleItem("firebrick");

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

    public static final DeferredItem<Item> ALUMINA_DUST =
            ITEMS.registerSimpleItem("alumina_dust");


    public static final DeferredItem<Item> ALUMINIUM_NUGGET =
            ITEMS.registerSimpleItem("aluminium_nugget");

    public static final DeferredItem<Item> ALUMINIUM_INGOT =
            ITEMS.registerSimpleItem("aluminium_ingot");

    public static final DeferredItem<Item> SILICON_CRYSTAL =
            ITEMS.registerSimpleItem("silicon_crystal");


    public static final DeferredItem<BlockItem> LASER_ENGRAVER =
            ITEMS.registerSimpleBlockItem(CIBlocks.LASER_ENGRAVER);

    /*
    public static final DeferredItem<BlockItem> INDUSTRIAL_CASING =
            ITEMS.registerSimpleBlockItem(CIBlocks.INDUSTRIAL_CASING);
*/

    public static final DeferredItem<BlockItem> MECHANICAL_SPOUT =
            ITEMS.registerSimpleBlockItem(CIBlocks.MECHANICAL_SPOUT);




    public static final DeferredItem<Item> TERRA_MUSIC_DISC =
            ITEMS.register("terra_music_disc",
                    () -> new Item(new Item.Properties().rarity(Rarity.RARE)
                            .jukeboxPlayable(CIModSounds.TERRA_SONG_KEY).stacksTo(1)));

    public static final DeferredItem<BlockItem> BLAST_FURNACE_HATCH =
            ITEMS.registerSimpleBlockItem(CIBlocks.BLAST_FURNACE_HATCH);

    public static final DeferredItem<WelderItem> WELDER =
            ITEMS.register("welder", () -> new WelderItem(new Item.Properties().durability(256)));

    public static void register(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
    }
}
