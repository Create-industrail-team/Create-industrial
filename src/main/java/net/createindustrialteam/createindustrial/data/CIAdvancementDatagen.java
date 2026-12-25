package net.createindustrialteam.createindustrial.data;

import net.createindustrialteam.createindustrial.CIBlocks;
import net.createindustrialteam.createindustrial.CIItems;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementType;
import net.minecraft.advancements.critereon.InventoryChangeTrigger;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.common.data.AdvancementProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

public class CIAdvancementDatagen extends AdvancementProvider {

    public CIAdvancementDatagen(
            PackOutput output,
            CompletableFuture<HolderLookup.Provider> registries,
            ExistingFileHelper existingFileHelper
    ) {
        super(output, registries, existingFileHelper, List.of(new CIAdvancementGenerator()));
    }

    private static final class CIAdvancementGenerator implements AdvancementGenerator {
        @Override
        public void generate(
                HolderLookup.Provider registries,
                Consumer<AdvancementHolder> saver,
                ExistingFileHelper existingFileHelper
        ) {


            //TODO: add proper translation texts

            // 1. Root Advancement (creates the tab in the Advancements screen)
            AdvancementHolder root = Advancement.Builder.advancement()
                    .display(
                            CIItems.WELDER.get(), // Replace with your mod's icon item
                            Component.translatable("advancements.createindustrial.root.title"),
                            Component.translatable("advancements.createindustrial.root.description"),
                            ResourceLocation.withDefaultNamespace("textures/gui/advancements/backgrounds/stone.png"),
                            AdvancementType.TASK,
                            false, // showToast
                            false, // announceToChat
                            false  // hidden
                    )
                    .addCriterion("has_welder", InventoryChangeTrigger.TriggerInstance.hasItems(CIItems.WELDER.get()))
                    .save(saver, ResourceLocation.fromNamespaceAndPath("createindustrial", "root"), existingFileHelper);


            AdvancementHolder BlastFurAdv = Advancement.Builder.advancement()
                    .parent(root)
                    .display(
                            CIItems.BLAST_FURNACE_HATCH.get(),
                            Component.translatable("advancements.createindustrial.first_machine.title"),
                            Component.translatable("advancements.createindustrial.first_machine.description"),
                            null, // Background is always null for non-root advancements
                            AdvancementType.GOAL,
                            true,  // showToast
                            true,  // announceToChat
                            false  // hidden
                    )
                    .addCriterion("made_bf", InventoryChangeTrigger.TriggerInstance.hasItems(Items.COPPER_INGOT))
                    .save(saver, ResourceLocation.fromNamespaceAndPath("createindustrial", "first_machine"), existingFileHelper);

            // =================== Aluminium branch ===================
            AdvancementHolder AlumAdv= Advancement.Builder.advancement()
                    .parent(BlastFurAdv)
                    .display(
                            CIItems.ALUMINIUM_INGOT.get(),
                            Component.translatable("advancements.createindustrial.aluminium_ingot.title"),
                            Component.translatable("advancements.createindustrial.aluminium_ingot.description"),
                            null, // Background is always null for non-root advancements
                            AdvancementType.GOAL,
                            true,  // showToast
                            true,  // announceToChat
                            false  // hidden
                    )
                    .addCriterion("has_aluminium", InventoryChangeTrigger.TriggerInstance.hasItems(CIItems.ALUMINIUM_INGOT.get()))
                    .save(saver, ResourceLocation.fromNamespaceAndPath("createindustrial", "aluminium_ingot"), existingFileHelper);

            AdvancementHolder WindTurbo= Advancement.Builder.advancement()
                    .parent(AlumAdv)
                    .display(
                            Items.DIRT, // TODO: add once commited!!!
                            Component.translatable("advancements.createindustrial.wind_turbine.title"),
                            Component.translatable("advancements.createindustrial.wind_turbine.description"),
                            null, // Background is always null for non-root advancements
                            AdvancementType.GOAL,
                            true,  // showToast
                            true,  // announceToChat
                            false  // hidden
                    )
                    .addCriterion("has_wind_turbine", InventoryChangeTrigger.TriggerInstance.hasItems(Items.DIRT))
                    .save(saver, ResourceLocation.fromNamespaceAndPath("createindustrial", "wind_turbine"), existingFileHelper);



            // =================== steel branch ===================
            AdvancementHolder SteelAdv = Advancement.Builder.advancement()
                    .parent(BlastFurAdv)
                    .display(
                            CIItems.STEEL_INGOT.get(),
                            Component.translatable("advancements.createindustrial.steel_ingot.title"),
                            Component.translatable("advancements.createindustrial.steel_ingot.description"),
                            null, // Background is always null for non-root advancements
                            AdvancementType.GOAL,
                            true,  // showToast
                            true,  // announceToChat
                            false  // hidden
                    )
                    .addCriterion("has_steel", InventoryChangeTrigger.TriggerInstance.hasItems(CIItems.STEEL_INGOT.get()))
                    .save(saver, ResourceLocation.fromNamespaceAndPath("createindustrial", "steel_ingot"), existingFileHelper);

            AdvancementHolder ReinConcAdv = Advancement.Builder.advancement()
                    .parent(SteelAdv)
                    .display(
                            CIItems.PLASTERED_REINFORCED_CONCRETE.get(),
                            Component.translatable("advancements.createindustrial.reinf_concrete.title"),
                            Component.translatable("advancements.createindustrial.reinf_concrete.description"),
                            null, // Background is always null for non-root advancements
                            AdvancementType.GOAL,
                            true,  // showToast
                            true,  // announceToChat
                            false  // hidden
                    )
                    .addCriterion("has_reinfconc", InventoryChangeTrigger.TriggerInstance.hasItems(CIItems.PLASTERED_REINFORCED_CONCRETE.get()))
                    .save(saver, ResourceLocation.fromNamespaceAndPath("createindustrial", "reinf_concrete"), existingFileHelper);

            // ==================== Laser engraver branch =======================
            AdvancementHolder LaserEngAdv = Advancement.Builder.advancement()
                    .parent(BlastFurAdv)
                    .display(
                            CIBlocks.LASER_ENGRAVER.get(),
                            Component.translatable("advancements.createindustrial.laser_engraver.title"),
                            Component.translatable("advancements.createindustrial.laser_engraver.description"),
                            null, // Background is always null for non-root advancements
                            AdvancementType.GOAL,
                            true,  // showToast
                            true,  // announceToChat
                            false  // hidden
                    )
                    .addCriterion("laser_engr", InventoryChangeTrigger.TriggerInstance.hasItems(CIBlocks.LASER_ENGRAVER.get()))
                    .save(saver, ResourceLocation.fromNamespaceAndPath("createindustrial", "laser_engr"), existingFileHelper);

            AdvancementHolder SpoutAdv = Advancement.Builder.advancement()
                    .parent(LaserEngAdv)
                    .display(
                            Items.DIRT, // TODO: add it once commited!!!!!!!!!!!!!
                            Component.translatable("advancements.createindustrial.mech_spout.title"),
                            Component.translatable("advancements.createindustrial.mech_spout.description"),
                            null, // Background is always null for non-root advancements
                            AdvancementType.GOAL,
                            true,  // showToast
                            true,  // announceToChat
                            false  // hidden
                    )
                    .addCriterion("mech_spout_adv", InventoryChangeTrigger.TriggerInstance.hasItems(Items.DIRT))
                    .save(saver, ResourceLocation.fromNamespaceAndPath("createindustrial", "mech_spout_adv"), existingFileHelper);

            AdvancementHolder SiliconAdv = Advancement.Builder.advancement()
                    .parent(SpoutAdv)
                    .display(
                            CIItems.SILICON_CHIP.get(),
                            Component.translatable("advancements.createindustrial.silicon_chip.title"),
                            Component.translatable("advancements.createindustrial.silicon_chip.description"),
                            null, // Background is always null for non-root advancements
                            AdvancementType.GOAL,
                            true,  // showToast
                            true,  // announceToChat
                            false  // hidden
                    )
                    .addCriterion("sili_chip_adv", InventoryChangeTrigger.TriggerInstance.hasItems(CIItems.SILICON_CHIP.get()))
                    .save(saver, ResourceLocation.fromNamespaceAndPath("createindustrial", "sili_chip_adv"), existingFileHelper);

            AdvancementHolder SolarPanel = Advancement.Builder.advancement()
                    .parent(SiliconAdv)
                    .display(
                            Items.DIRT, //TODO:add once commited
                            Component.translatable("advancements.createindustrial.solar_panel.title"),
                            Component.translatable("advancements.createindustrial.solar_panel.description"),
                            null, // Background is always null for non-root advancements
                            AdvancementType.GOAL,
                            true,  // showToast
                            true,  // announceToChat
                            false  // hidden
                    )
                    .addCriterion("solar_panel", InventoryChangeTrigger.TriggerInstance.hasItems(Items.DIRT))
                    .save(saver, ResourceLocation.fromNamespaceAndPath("createindustrial", "solar_panel"), existingFileHelper);


        }



    }
}
