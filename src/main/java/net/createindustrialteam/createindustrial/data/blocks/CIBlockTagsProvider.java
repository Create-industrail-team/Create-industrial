package net.createindustrialteam.createindustrial.data.blocks;

import net.createindustrialteam.createindustrial.CIBlocks;
import net.createindustrialteam.createindustrial.CreateIndustrial;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.BlockTags;
import net.neoforged.neoforge.common.data.BlockTagsProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.CompletableFuture;

public class CIBlockTagsProvider extends BlockTagsProvider {

    public CIBlockTagsProvider(PackOutput output,
                               CompletableFuture<HolderLookup.Provider> lookupProvider,
                               @Nullable ExistingFileHelper existingFileHelper) {
        super(output, lookupProvider, CreateIndustrial.MODID, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        tag(BlockTags.WALLS)
                .add(CIBlocks.REINFORCED_CONCRETE_WALL.get());

        tag(BlockTags.MINEABLE_WITH_PICKAXE)
                .add(CIBlocks.BAUXITE_ORE.get())
                .add(CIBlocks.BLOCK_OF_STEEL.get())
                .add(CIBlocks.REFRACTORY_BRICKS.get())
                .add(CIBlocks.BLAST_FURNACE_HATCH.get())

                .add(CIBlocks.REINFORCED_CONCRETE.get())
                .add(CIBlocks.PLASTERED_REINFORCED_CONCRETE.get())
                .add(CIBlocks.REINFORCED_CONCRETE_SLAB.get())
                .add(CIBlocks.REINFORCED_CONCRETE_STAIRS.get())

                .add(CIBlocks.LASER_ENGRAVER.get())
                .add(CIBlocks.REINFORCED_CONCRETE_STAIRS.get())
                .add(CIBlocks.SOLAR_PANEL_OUTPUT.get())

                .add(CIBlocks.BLOCK_OF_ALUMINIUM.get());

        tag(BlockTags.MINEABLE_WITH_SHOVEL)
                .add(CIBlocks.FIRECLAY.get());

    }



}