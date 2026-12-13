package net.createindustrialteam.createindustrial.data.items;

import net.createindustrialteam.createindustrial.CIBlocks;
import net.createindustrialteam.createindustrial.CIItems;
import net.createindustrialteam.createindustrial.CreateIndustrial;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.ItemTagsProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.CompletableFuture;

public class CIItemTagsProvider extends ItemTagsProvider {

    public static final TagKey<Item> INGOTS_STEEL = commonTag("ingots/steel");
    public static final TagKey<Item> NUGGETS_STEEL = commonTag("nuggets/steel");
    public static final TagKey<Item> PLATES_STEEL = commonTag("plates/steel");
    public static final TagKey<Item> STORAGE_BLOCKS_STEEL = commonTag("storage_blocks/steel");

    public static final TagKey<Item> INGOTS_ALUMINIUM = commonTag("ingots/aluminium");
    public static final TagKey<Item> NUGGETS_ALUMINIUM = commonTag("nuggets/aluminium");
    public static final TagKey<Item> STORAGE_BLOCKS_ALUMINIUM = commonTag("storage_blocks/aluminium");



    private static TagKey<Item> commonTag(String name) {
        return ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", name));
    }

    public CIItemTagsProvider(
            PackOutput output,
            CompletableFuture<HolderLookup.Provider> lookupProvider,
            CompletableFuture<TagLookup<Block>> blockTags,
            @Nullable ExistingFileHelper existingFileHelper
    ) {
        super(output, lookupProvider, blockTags, CreateIndustrial.MODID, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {

        this.tag(INGOTS_STEEL).add(CIItems.STEEL_INGOT.get());
        this.tag(NUGGETS_STEEL).add(CIItems.STEEL_NUGGET.get());
        this.tag(PLATES_STEEL).add(CIItems.STEEL_PLATE.get());
        this.tag(STORAGE_BLOCKS_STEEL).add(CIBlocks.BLOCK_OF_STEEL.asItem());

        this.tag(STORAGE_BLOCKS_ALUMINIUM).add(CIBlocks.BLOCK_OF_ALUMINIUM.asItem());
        this.tag(INGOTS_ALUMINIUM).add(CIItems.ALUMINIUM_INGOT.get());
        this.tag(NUGGETS_ALUMINIUM).add(CIItems.ALUMINIUM_NUGGET.get());


        this.tag(Tags.Items.INGOTS).addTag(INGOTS_ALUMINIUM);
        this.tag(Tags.Items.NUGGETS).addTag(NUGGETS_ALUMINIUM);
        this.tag(Tags.Items.STORAGE_BLOCKS).addTag(STORAGE_BLOCKS_ALUMINIUM);

        this.tag(Tags.Items.INGOTS).addTag(INGOTS_STEEL);
        this.tag(Tags.Items.NUGGETS).addTag(NUGGETS_STEEL);
        this.tag(Tags.Items.STORAGE_BLOCKS).addTag(STORAGE_BLOCKS_STEEL);
    }
}