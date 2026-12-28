package net.createindustrialteam.createindustrial.data.items;

import net.createindustrialteam.createindustrial.CIItems;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.BlockItem;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.registries.DeferredItem;

public class CIItemDataGen extends ItemModelProvider {
        public CIItemDataGen(PackOutput output, String modId, ExistingFileHelper existingFileHelper) {
            super(output, modId, existingFileHelper);
        }

        @Override
        protected void registerModels() {
            basicItem(CIItems.FIREBRICK.get());
            basicItem(CIItems.FIRECLAY.get());

            basicItem(CIItems.STEEL_PLATE.get());
            basicItem(CIItems.STEEL_NUGGET.get());
            basicItem(CIItems.STEEL_INGOT.get());

            basicItem(CIItems.ALUMINIUM_NUGGET.get());
            basicItem(CIItems.ALUMINIUM_INGOT.get());
            basicItem(CIItems.BAUXITE_POWDER.get());

            basicItem(CIItems.IMPURE_SILICON_DUST.get());
            basicItem(CIItems.PURE_SILICON_DUST.get());
            basicItem(CIItems.SILICON_WAFER.get());
            basicItem(CIItems.PRINTED_SILICON_WAFER.get());
            basicItem(CIItems.SILICON_CRYSTAL.get());
            basicItem(CIItems.SILICON_CHIP.get());
            basicItem(CIItems.QUARTZITE_DUST.get());

            basicItem(CIItems.TERRA_MUSIC_DISC.get());

            handheldItem(CIItems.WELDER.get());


    }

    }
