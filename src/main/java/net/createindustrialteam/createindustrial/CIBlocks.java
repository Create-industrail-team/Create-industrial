package net.createindustrialteam.createindustrial;

import com.simibubi.create.api.stress.BlockStressValues;
import com.simibubi.create.content.processing.AssemblyOperatorBlockItem;
import com.simibubi.create.foundation.data.BlockStateGen;
import com.simibubi.create.foundation.data.CreateRegistrate;
import com.simibubi.create.foundation.data.SharedProperties;
import com.tterrag.registrate.builders.BlockBuilder;
import com.tterrag.registrate.providers.ProviderType;
import com.tterrag.registrate.util.entry.BlockEntry;
import com.tterrag.registrate.util.nullness.NonNullConsumer;
import com.tterrag.registrate.util.nullness.NonNullUnaryOperator;
import net.createindustrialteam.createindustrial.blocks.mechanical_spout.MechanicalSpoutBlock;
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

import java.util.LinkedList;

import java.util.Optional;

import static com.simibubi.create.foundation.data.ModelGen.customItemModel;
import static com.simibubi.create.foundation.data.TagGen.axeOrPickaxe;
import static net.createindustrialteam.createindustrial.CreateIndustrial.MODID;

public class CIBlocks {
    public static final CreateRegistrate REGISTRATE = CreateIndustrial.registrate();

    public static LinkedList<Runnable> doLater = new LinkedList<>();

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


    public static NonNullConsumer<? super Block> setImpact(double value) {
        return (block) -> BlockStressValues.IMPACTS.register(block, () -> value);
    }

    public static <B extends Block, P> NonNullUnaryOperator<BlockBuilder<B, P>> setCapacity(double value) {
        return builder -> {
            doLater.add(() -> BlockStressValues.CAPACITIES.register(builder.getEntry(), () -> value));
            return builder;
        };
    }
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


    public static final DeferredBlock<IndustrialPortBlock> INDUSTRIAL_PORT = BLOCKS.registerBlock(
            "industrial_port", IndustrialPortBlock::new,
            BlockBehaviour.Properties.of().sound(SoundType.DEEPSLATE_BRICKS)
                    .strength(0.3f, 6f).requiresCorrectToolForDrops().noLootTable());


    public static final DeferredBlock<BlastFurnaceHatchBlock> BLAST_FURNACE_HATCH = BLOCKS.registerBlock(
            "blast_furnace_hatch",
            BlastFurnaceHatchBlock::new,
            BlockBehaviour.Properties.of()
                    .sound(SoundType.DEEPSLATE_BRICKS)
                    .strength(0.3f,6f)
                    .requiresCorrectToolForDrops()
    );

    public static final DeferredBlock<MoltenSurfaceBlock> MOLTEN_SURFACE = BLOCKS.registerBlock(
            "molten_surface", MoltenSurfaceBlock::new,
            BlockBehaviour.Properties.of().noCollission().noOcclusion().noLootTable()
    );


    //basic blocks

    public static final DeferredBlock<Block> REINFORCED_CONCRETE = BLOCKS.registerSimpleBlock(
            "reinforced_concrete",
            BlockBehaviour.Properties.of()
                    .sound(SoundType.STONE)
                    .strength(0.9f,8f)
                    .requiresCorrectToolForDrops()

    );

    public static final DeferredBlock<Block> FIRECLAY = BLOCKS.register(
            "fireclay",
            () -> new Block(BlockBehaviour.Properties.ofLegacyCopy(Blocks.CLAY).noLootTable())
    );

    public static final DeferredBlock<Block> BLOCK_OF_ALUMINIUM = BLOCKS.registerSimpleBlock(
            "block_of_aluminium",
            BlockBehaviour.Properties.of()
                    .sound(SoundType.METAL)
                    .strength(0.5f,1f)
                    .requiresCorrectToolForDrops()

    );


    public static final DeferredBlock<Block> PLASTERED_REINFORCED_CONCRETE = BLOCKS.registerSimpleBlock(
            "plastered_reinforced_concrete",
            BlockBehaviour.Properties.of()
                    .sound(SoundType.STONE)
                    .strength(0.9f,8f)
                    .requiresCorrectToolForDrops()

    );


    public static final DeferredBlock<Block> BLOCK_OF_STEEL = BLOCKS.registerSimpleBlock(
            "block_of_steel",
            BlockBehaviour.Properties.of()
                    .sound(SoundType.METAL)
                    .strength(0.3f,6f)
                    .requiresCorrectToolForDrops()

    );

    public static final DeferredBlock<Block> REFRACTORY_BRICKS = BLOCKS.registerSimpleBlock(
            "refractory_bricks",
            BlockBehaviour.Properties.of()
                    .sound(SoundType.DEEPSLATE_BRICKS)
                    .strength(0.3f,6f)
                    .requiresCorrectToolForDrops()

    );



    public static final DeferredBlock<Block> CONDENSING_MESH = BLOCKS.registerSimpleBlock(
            "condensing_mesh",
            BlockBehaviour.Properties.of()
                    .sound(SoundType.COPPER_GRATE)
                    .strength(0.2f,0.5f)
                    .requiresCorrectToolForDrops()
                    .noOcclusion()

    );



 public static final DeferredBlock<Block> BAUXITE_ORE = BLOCKS.registerSimpleBlock(
        "bauxite_ore",
        BlockBehaviour.Properties.of()
                .sound(SoundType.METAL)
                .strength(0.5f,1f)
                .requiresCorrectToolForDrops()

);

    public static final DeferredBlock<Block> ALUMINA_DUST_LAYER = BLOCKS.registerSimpleBlock(
            "alumina_dust_layer",
            BlockBehaviour.Properties.of()
                    .sound(SoundType.SAND)
                    .strength(0.5f,1f)
                    .requiresCorrectToolForDrops()

    );

     public static final DeferredBlock<SlabBlock> REINFORCED_CONCRETE_SLAB = BLOCKS.register(
            "reinforced_concrete_slab",
             () -> new SlabBlock(
                     BlockBehaviour.Properties.of()
                     .sound(SoundType.STONE)
                     .strength(0.5f,1f)
                     .requiresCorrectToolForDrops()
             ));
    public static final DeferredBlock<WallBlock> REINFORCED_CONCRETE_WALL = BLOCKS.register(
            "reinforced_concrete_wall",
            () -> new WallBlock(BlockBehaviour.Properties.of()
                    .sound(SoundType.STONE)
                    .strength(0.5f,1f)
                    .requiresCorrectToolForDrops()
            )
    );

     public static final DeferredBlock<StairBlock> REINFORCED_CONCRETE_STAIRS = BLOCKS.register(
            "reinforced_concrete_stairs",
             () -> new StairBlock(REINFORCED_CONCRETE.get().defaultBlockState(), BlockBehaviour.Properties.of()
                     .sound(SoundType.STONE)
                    .strength(0.5f,1f)
                     .requiresCorrectToolForDrops()
             )
    );

    public static final BlockEntry<MechanicalSpoutBlock> MECHANICAL_SPOUT =
            REGISTRATE.block("mechanical_spout", MechanicalSpoutBlock::new)
                    .initialProperties(SharedProperties::stone)
                    .properties(BlockBehaviour.Properties::noOcclusion)
                    .transform(axeOrPickaxe())
                    .blockstate(BlockStateGen.axisBlockProvider(false))
                    .onRegister(setImpact(8.0))
                    .item(AssemblyOperatorBlockItem::new)
                    .transform(customItemModel())
                    .register();

    public static final BlockEntry<LaserEngraverBlock> LASER_ENGRAVER =
            REGISTRATE.block("laser_engraver", LaserEngraverBlock::new)
                    .initialProperties(SharedProperties::stone)
                    .properties(BlockBehaviour.Properties::noOcclusion)
                    .transform(axeOrPickaxe())
                    .blockstate(BlockStateGen.horizontalBlockProvider(true))
                    .item(AssemblyOperatorBlockItem::new)
                    .transform(customItemModel())
                    .register();




    static {
        REGISTRATE.setCreativeTab(CICreativeModeTabs.CREATE_INDUSTRIAL_TAB);
    }



    //Marker
    public static void register(IEventBus modEventBus){
        BLOCKS.register(modEventBus);
    }
}