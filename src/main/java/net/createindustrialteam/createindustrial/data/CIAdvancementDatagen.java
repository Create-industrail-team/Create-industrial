package net.createindustrialteam.createindustrial.data;

import net.createindustrialteam.createindustrial.CIBlocks;
import net.createindustrialteam.createindustrial.CIItems;
import net.createindustrialteam.createindustrial.CreateIndustrial;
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

            AdvancementHolder root = Advancement.Builder.advancement()
                    .display(
                            CIItems.WELDER.get(),
                            Component.translatable("advancements.createindustrial.root.title"),
                            Component.translatable("advancements.createindustrial.root.description"),
                            ResourceLocation.fromNamespaceAndPath(CreateIndustrial.MODID,"textures/gui/advancements/backgrounds/root.png"),
                            AdvancementType.TASK,
                            false,
                            false,
                            false
                    )
                    .addCriterion("has_welder", InventoryChangeTrigger.TriggerInstance.hasItems(CIItems.WELDER.get()))
                    .save(saver, ResourceLocation.fromNamespaceAndPath("createindustrial", "root"), existingFileHelper);

            AdvancementHolder furnace = Advancement.Builder.advancement()
                    .parent(root)
                    .display(
                            CIItems.BLAST_FURNACE_HATCH.get(),
                            Component.translatable("advancements.createindustrial.first_machine.title"),
                            Component.translatable("advancements.createindustrial.first_machine.description"),
                            null,
                            AdvancementType.GOAL,
                            true,
                            true,
                            false
                    )
                    .addCriterion("made_bf", InventoryChangeTrigger.TriggerInstance.hasItems(Items.COPPER_INGOT))
                    .save(saver, ResourceLocation.fromNamespaceAndPath("createindustrial", "first_machine"), existingFileHelper);

            AdvancementHolder aluminium = Advancement.Builder.advancement()
                    .parent(furnace)
                    .display(
                            CIItems.ALUMINIUM_INGOT.get(),
                            Component.translatable("advancements.createindustrial.aluminium_ingot.title"),
                            Component.translatable("advancements.createindustrial.aluminium_ingot.description"),
                            null,
                            AdvancementType.GOAL,
                            true,
                            true,
                            false
                    )
                    .addCriterion("has_aluminium", InventoryChangeTrigger.TriggerInstance.hasItems(CIItems.ALUMINIUM_INGOT.get()))
                    .save(saver, ResourceLocation.fromNamespaceAndPath("createindustrial", "aluminium_ingot"), existingFileHelper);

            Advancement.Builder.advancement()
                    .parent(aluminium)
                    .display(
                            CIItems.INDUSTRIAL_SAIL.get(),
                            Component.translatable("advancements.createindustrial.wind_turbine.title"),
                            Component.translatable("advancements.createindustrial.wind_turbine.description"),
                            null,
                            AdvancementType.GOAL,
                            true,
                            true,
                            false
                    )
                    .addCriterion("has_wind_turbine", InventoryChangeTrigger.TriggerInstance.hasItems(CIItems.INDUSTRIAL_SAIL.get()))
                    .save(saver, ResourceLocation.fromNamespaceAndPath("createindustrial", "wind_turbine"), existingFileHelper);

            AdvancementHolder steel = Advancement.Builder.advancement()
                    .parent(furnace)
                    .display(
                            CIItems.STEEL_INGOT.get(),
                            Component.translatable("advancements.createindustrial.steel_ingot.title"),
                            Component.translatable("advancements.createindustrial.steel_ingot.description"),
                            null,
                            AdvancementType.TASK,
                            true,
                            true,
                            false
                    )
                    .addCriterion("has_steel", InventoryChangeTrigger.TriggerInstance.hasItems(CIItems.STEEL_INGOT.get()))
                    .save(saver, ResourceLocation.fromNamespaceAndPath("createindustrial", "steel_ingot"), existingFileHelper);

            Advancement.Builder.advancement()
                    .parent(steel)
                    .display(
                            CIItems.PLASTERED_REINFORCED_CONCRETE.get(),
                            Component.translatable("advancements.createindustrial.reinf_concrete.title"),
                            Component.translatable("advancements.createindustrial.reinf_concrete.description"),
                            null,
                            AdvancementType.GOAL,
                            true,
                            true,
                            false
                    )
                    .addCriterion("has_reinfconc", InventoryChangeTrigger.TriggerInstance.hasItems(CIItems.PLASTERED_REINFORCED_CONCRETE.get()))
                    .save(saver, ResourceLocation.fromNamespaceAndPath("createindustrial", "reinf_concrete"), existingFileHelper);

            AdvancementHolder laserEngraver = Advancement.Builder.advancement()
                    .parent(furnace)
                    .display(
                            CIBlocks.LASER_ENGRAVER.get(),
                            Component.translatable("advancements.createindustrial.laser_engraver.title"),
                            Component.translatable("advancements.createindustrial.laser_engraver.description"),
                            null,
                            AdvancementType.GOAL,
                            true,
                            true,
                            false
                    )
                    .addCriterion("laser_engr", InventoryChangeTrigger.TriggerInstance.hasItems(CIBlocks.LASER_ENGRAVER.get()))
                    .save(saver, ResourceLocation.fromNamespaceAndPath("createindustrial", "laser_engr"), existingFileHelper);

            AdvancementHolder spout = Advancement.Builder.advancement()
                    .parent(laserEngraver)
                    .display(
                            CIBlocks.MECHANICAL_SPOUT.get(), // Pending mechanical spout registration.
                            Component.translatable("advancements.createindustrial.mech_spout.title"),
                            Component.translatable("advancements.createindustrial.mech_spout.description"),
                            null,
                            AdvancementType.TASK,
                            true,
                            true,
                            false
                    )
                    .addCriterion("mech_spout_adv", InventoryChangeTrigger.TriggerInstance.hasItems(CIItems.MECHANICAL_SPOUT.get()))
                    .save(saver, ResourceLocation.fromNamespaceAndPath("createindustrial", "mech_spout_adv"), existingFileHelper);

            AdvancementHolder siliconChip = Advancement.Builder.advancement()
                    .parent(spout)
                    .display(
                            CIItems.SILICON_CHIP.get(),
                            Component.translatable("advancements.createindustrial.silicon_chip.title"),
                            Component.translatable("advancements.createindustrial.silicon_chip.description"),
                            null,
                            AdvancementType.TASK,
                            true,
                            true,
                            false
                    )
                    .addCriterion("sili_chip_adv", InventoryChangeTrigger.TriggerInstance.hasItems(CIItems.SILICON_CHIP.get()))
                    .save(saver, ResourceLocation.fromNamespaceAndPath("createindustrial", "sili_chip_adv"), existingFileHelper);

            Advancement.Builder.advancement()
                    .parent(siliconChip)
                    .display(
                            CIItems.SOLAR_PANEL_OUTPUT.get(),
                            Component.translatable("advancements.createindustrial.solar_panel.title"),
                            Component.translatable("advancements.createindustrial.solar_panel.description"),
                            null,
                            AdvancementType.TASK,
                            true,
                            true,
                            false
                    )
                    .addCriterion("solar_panel", InventoryChangeTrigger.TriggerInstance.hasItems(CIItems.SOLAR_PANEL_OUTPUT.get()))
                    .save(saver, ResourceLocation.fromNamespaceAndPath("createindustrial", "solar_panel"), existingFileHelper);

        }

    }
}
