package net.createindustrialteam.createindustrial;

import com.simibubi.create.content.kinetics.base.SingleAxisRotatingVisual;
import com.simibubi.create.foundation.data.CreateRegistrate;
import com.tterrag.registrate.util.entry.BlockEntityEntry;
import net.createindustrialteam.createindustrial.blocks.laser_engraver.LaserEngraverBlockEntity;
import net.createindustrialteam.createindustrial.blocks.laser_engraver.LaserEngraverRenderer;
import net.createindustrialteam.createindustrial.blocks.laser_engraver.LaserEngraverVisual;
import net.createindustrialteam.createindustrial.foundry.BlastFurnaceBlockEntity;
import net.createindustrialteam.createindustrial.foundry.FurnaceConnections;
import net.createindustrialteam.createindustrial.solar.SolarPanelOutputBlockEntity;
import net.createindustrialteam.createindustrial.wind.IndustrialWindmillBearingBlockEntity;
import net.createindustrialteam.createindustrial.blocks.mechanical_spout.MechanicalSpoutBlockEntity;
import net.createindustrialteam.createindustrial.blocks.mechanical_spout.MechanicalSpoutRenderer;
import net.createindustrialteam.createindustrial.blocks.mechanical_spout.MechanicalSpoutVisual;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class CIBlockEntities {
    public static final CreateRegistrate REGISTRATE = CreateIndustrial.registrate();

    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_TYPES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, CreateIndustrial.MODID);

    public static final BlockEntityEntry<LaserEngraverBlockEntity> LASER_ENGRAVER_BLOCK = REGISTRATE
            .blockEntity("laser_engraver", LaserEngraverBlockEntity::new)
            //TODO:Fix
            //.visual(() -> LaserEngraverVisual::new)
            .validBlocks(CIBlocks.LASER_ENGRAVER)
            .renderer(() -> LaserEngraverRenderer::new)
            .register();

    public static final BlockEntityEntry<MechanicalSpoutBlockEntity> MECHANICAL_SPOUT_BLOCK = REGISTRATE
            .blockEntity("mechanical_spout", MechanicalSpoutBlockEntity::new)
            .visual(() -> MechanicalSpoutVisual::new)
            .validBlocks(CIBlocks.MECHANICAL_SPOUT)
            .renderer(() -> MechanicalSpoutRenderer::new)
            .register();

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BlastFurnaceBlockEntity>> BLAST_FURNACE =
            BLOCK_ENTITY_TYPES.register("blast_furnace", () -> BlockEntityType.Builder.of(
                    BlastFurnaceBlockEntity::new, CIBlocks.BLAST_FURNACE_HATCH.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SolarPanelOutputBlockEntity>> SOLAR_OUTPUT =
            BLOCK_ENTITY_TYPES.register("solar_panel_output", () -> BlockEntityType.Builder.of(
                    SolarPanelOutputBlockEntity::new, CIBlocks.SOLAR_PANEL_OUTPUT.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<IndustrialWindmillBearingBlockEntity>> INDUSTRIAL_WINDMILL =
            BLOCK_ENTITY_TYPES.register("industrial_windmill_bearing", () -> BlockEntityType.Builder.of(
                    IndustrialWindmillBearingBlockEntity::new, CIBlocks.INDUSTRIAL_WINDMILL_BEARING.get()).build(null));

    public static void register(IEventBus modEventBus) {
        BLOCK_ENTITY_TYPES.register(modEventBus);
        modEventBus.addListener(CIBlockEntities::registerFurnaceCapabilities);
    }

    private static void registerFurnaceCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, BLAST_FURNACE.get(),
                (furnace, side) -> furnace.automationAvailable() ? furnace.itemAutomation() : null);
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, BLAST_FURNACE.get(),
                (furnace, side) -> furnace.automationAvailable() ? furnace.fluidAutomation() : null);
        event.registerBlock(Capabilities.ItemHandler.BLOCK, (level, pos, state, entity, side) -> {
            BlastFurnaceBlockEntity furnace = FurnaceConnections.resolve(level, pos);
            return furnace == null ? null : furnace.itemAutomation();
        }, CIBlocks.REFRACTORY_BRICKS.get());
        event.registerBlock(Capabilities.FluidHandler.BLOCK, (level, pos, state, entity, side) -> {
            BlastFurnaceBlockEntity furnace = FurnaceConnections.resolve(level, pos);
            return furnace == null ? null : furnace.fluidAutomation();
        }, CIBlocks.REFRACTORY_BRICKS.get());
    }
}
