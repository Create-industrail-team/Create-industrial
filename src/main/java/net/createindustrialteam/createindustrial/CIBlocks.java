package net.createindustrialteam.createindustrial;

import com.simibubi.create.foundation.data.BlockStateGen;
import com.simibubi.create.foundation.data.CreateRegistrate;
import com.simibubi.create.foundation.data.SharedProperties;
import com.tterrag.registrate.providers.ProviderType;
import com.tterrag.registrate.util.entry.BlockEntry;
import net.createindustrialteam.createindustrial.blocks.BlastFurnaceHatchBlock;
import net.createindustrialteam.createindustrial.blocks.IndustrialPortBlock;
import net.createindustrialteam.createindustrial.blocks.LogicGateBlock;
import net.createindustrialteam.createindustrial.blocks.MoltenSurfaceBlock;
import net.createindustrialteam.createindustrial.blocks.RefractoryBricksBlock;
import net.createindustrialteam.createindustrial.blocks.laser_engraver.LaserEngraverBlock;
import net.createindustrialteam.createindustrial.solar.SolarPanelBlock;
import net.createindustrialteam.createindustrial.solar.SolarPanelOutputBlock;
import net.createindustrialteam.createindustrial.wind.IndustrialSailBlock;
import net.createindustrialteam.createindustrial.wind.IndustrialWindmillBearingBlock;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.Optional;

import static com.simibubi.create.foundation.data.TagGen.axeOrPickaxe;
import static net.createindustrialteam.createindustrial.CreateIndustrial.MODID;

public class CIBlocks {
    public static final CreateRegistrate REGISTRATE = CreateIndustrial.registrate();

    public static final DeferredRegister.Blocks BLOCKS =
            DeferredRegister.createBlocks(MODID);

    public static final DeferredBlock<SolarPanelBlock> SOLAR_PANEL = BLOCKS.registerBlock(
            "solar_panel", SolarPanelBlock::new,
            BlockBehaviour.Properties.of().sound(SoundType.METAL).strength(1.5f, 4f)
                    .requiresCorrectToolForDrops().noOcclusion());
    public static final DeferredBlock<SolarPanelOutputBlock> SOLAR_PANEL_OUTPUT = BLOCKS.registerBlock(
            "solar_panel_output", SolarPanelOutputBlock::new,
            BlockBehaviour.Properties.of().sound(SoundType.METAL).strength(3f, 6f)
                    .requiresCorrectToolForDrops().noOcclusion());
    public static final DeferredBlock<IndustrialWindmillBearingBlock> INDUSTRIAL_WINDMILL_BEARING = BLOCKS.registerBlock(
            "industrial_windmill_bearing", IndustrialWindmillBearingBlock::new,
            BlockBehaviour.Properties.of().sound(SoundType.METAL).strength(4f, 6f)
                    .requiresCorrectToolForDrops().noOcclusion());
    public static final DeferredBlock<IndustrialSailBlock> INDUSTRIAL_SAIL = BLOCKS.registerBlock(
            "industrial_sail", IndustrialSailBlock::new,
            BlockBehaviour.Properties.of().sound(SoundType.METAL).strength(2f, 4f)
                    .requiresCorrectToolForDrops().noOcclusion());

    // commented out by yassino's request

    //public static final DeferredBlock<LogicGateBlock> LOGIC_GATE = BLOCKS.registerBlock("logic_gate", LogicGateBlock::new, logicGateProperties());

    public static final DeferredBlock<LogicGateBlock.Fixed> LOGIC_GATE_AND = gate(LogicGateBlock.Mode.AND);
    public static final DeferredBlock<LogicGateBlock.Fixed> LOGIC_GATE_OR = gate(LogicGateBlock.Mode.OR);
    public static final DeferredBlock<LogicGateBlock.Fixed> LOGIC_GATE_XOR = gate(LogicGateBlock.Mode.XOR);
    public static final DeferredBlock<LogicGateBlock.Fixed> LOGIC_GATE_NOT = gate(LogicGateBlock.Mode.NOT);
    public static final DeferredBlock<LogicGateBlock.Fixed> LOGIC_GATE_NAND = gate(LogicGateBlock.Mode.NAND);
    public static final DeferredBlock<LogicGateBlock.Fixed> LOGIC_GATE_NOR = gate(LogicGateBlock.Mode.NOR);
    public static final DeferredBlock<LogicGateBlock.Fixed> LOGIC_GATE_XNOR = gate(LogicGateBlock.Mode.XNOR);

    private static DeferredBlock<LogicGateBlock.Fixed> gate(LogicGateBlock.Mode mode) {
        return BLOCKS.registerBlock("logic_gate_" + mode.getSerializedName(),
                properties -> new LogicGateBlock.Fixed(properties, mode), logicGateProperties());
    }

    private static BlockBehaviour.Properties logicGateProperties() {
        return BlockBehaviour.Properties.of().instabreak().sound(SoundType.STONE)
                .noOcclusion().pushReaction(PushReaction.DESTROY);
    }

    public static final DeferredBlock<BlastFurnaceHatchBlock> BLAST_FURNACE_HATCH = BLOCKS.registerBlock(
            "blast_furnace_hatch",
            BlastFurnaceHatchBlock::new,
            BlockBehaviour.Properties.of()
                    .sound(SoundType.DEEPSLATE_BRICKS)
                    .strength(0.3f, 6f)
                    .requiresCorrectToolForDrops()
                    .lightLevel(state -> state.getValue(BlastFurnaceHatchBlock.LIT) ? 9 : 0)
);
    public static final DeferredBlock<MoltenSurfaceBlock> MOLTEN_SURFACE = BLOCKS.registerBlock(
            "molten_surface", MoltenSurfaceBlock::new,
            BlockBehaviour.Properties.of().noCollission().noOcclusion().noLootTable()
                    .lightLevel(state -> 10).strength(0.2f).replaceable());

    // Retained for V18 saves. The furnace converts these to refractory bricks.
    public static final DeferredBlock<IndustrialPortBlock> INDUSTRIAL_PORT = BLOCKS.registerBlock(
            "industrial_port", IndustrialPortBlock::new,
            BlockBehaviour.Properties.of().sound(SoundType.DEEPSLATE_BRICKS)
                    .strength(0.3f, 6f).requiresCorrectToolForDrops().noLootTable());

    public static final DeferredBlock<Block> REINFORCED_CONCRETE = BLOCKS.registerSimpleBlock(
            "reinforced_concrete", BlockBehaviour.Properties.of().sound(SoundType.STONE)
                    .strength(0.9f, 8f).requiresCorrectToolForDrops());

    public static final DeferredBlock<Block> FIRECLAY = BLOCKS.register(
            "fireclay",
            () -> new Block(BlockBehaviour.Properties.ofLegacyCopy(Blocks.CLAY).noLootTable())
    );

    public static final DeferredBlock<Block> BLOCK_OF_ALUMINIUM = BLOCKS.registerSimpleBlock(
            "block_of_aluminium", BlockBehaviour.Properties.of().sound(SoundType.METAL)
                    .strength(0.5f, 1f).requiresCorrectToolForDrops());

    public static final DeferredBlock<Block> PLASTERED_REINFORCED_CONCRETE = BLOCKS.registerSimpleBlock(
            "plastered_reinforced_concrete", BlockBehaviour.Properties.of().sound(SoundType.STONE)
                    .strength(0.9f, 8f).requiresCorrectToolForDrops());

    public static final DeferredBlock<Block> BLOCK_OF_STEEL = BLOCKS.registerSimpleBlock(
            "block_of_steel", BlockBehaviour.Properties.of().sound(SoundType.METAL)
                    .strength(0.3f, 6f).requiresCorrectToolForDrops());

    public static final DeferredBlock<RefractoryBricksBlock> REFRACTORY_BRICKS = BLOCKS.registerBlock(
            "refractory_bricks", RefractoryBricksBlock::new,
            BlockBehaviour.Properties.of()
                    .sound(SoundType.DEEPSLATE_BRICKS)
                    .strength(0.3f, 6f)
                    .requiresCorrectToolForDrops());

    public static final DeferredBlock<Block> BAUXITE_ORE = BLOCKS.registerSimpleBlock(
            "bauxite_ore", BlockBehaviour.Properties.of().sound(SoundType.METAL)
                    .strength(0.5f, 1f).requiresCorrectToolForDrops());

    public static final DeferredBlock<SlabBlock> REINFORCED_CONCRETE_SLAB = BLOCKS.register(
            "reinforced_concrete_slab", () -> new SlabBlock(concreteProperties()));

    public static final DeferredBlock<WallBlock> REINFORCED_CONCRETE_WALL = BLOCKS.register(
            "reinforced_concrete_wall", () -> new WallBlock(concreteProperties()));

    public static final DeferredBlock<StairBlock> REINFORCED_CONCRETE_STAIRS = BLOCKS.register(
            "reinforced_concrete_stairs",
            () -> new StairBlock(REINFORCED_CONCRETE.get().defaultBlockState(), concreteProperties()));

    private static BlockBehaviour.Properties concreteProperties() {
        return BlockBehaviour.Properties.of().sound(SoundType.STONE)
                .strength(0.5f, 1f).requiresCorrectToolForDrops();
    }

    public static final BlockEntry<LaserEngraverBlock> LASER_ENGRAVER =
            REGISTRATE.block("laser_engraver", LaserEngraverBlock::new)
                    .initialProperties(SharedProperties::stone)
                    .properties(BlockBehaviour.Properties::noOcclusion)
                    .transform(axeOrPickaxe())
                    .blockstate(BlockStateGen.horizontalBlockProvider(true))
                    .register();

    static {
        REGISTRATE.setCreativeTab(CICreativeModeTabs.CREATE_INDUSTRIAL_TAB);
        REGISTRATE.addDataGenerator(ProviderType.BLOCK_TAGS, tags ->
                tags.addTag(BlockTags.MINEABLE_WITH_PICKAXE)
                        .add(REFRACTORY_BRICKS.getKey(), BLAST_FURNACE_HATCH.getKey(),
                                SOLAR_PANEL.getKey(), SOLAR_PANEL_OUTPUT.getKey(),
                                INDUSTRIAL_SAIL.getKey(), INDUSTRIAL_WINDMILL_BEARING.getKey()));
    }

    public static void register(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
    }
}
