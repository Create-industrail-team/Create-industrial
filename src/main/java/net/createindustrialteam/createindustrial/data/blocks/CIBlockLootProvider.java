package net.createindustrialteam.createindustrial.data.blocks;

import net.createindustrialteam.createindustrial.CIBlocks;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.Set;

public class CIBlockLootProvider extends BlockLootSubProvider {

    public CIBlockLootProvider(HolderLookup.Provider registries) {
        super(Set.of(), FeatureFlags.REGISTRY.allFlags(), registries);
    }

    @Override
    protected void generate() {
        add(CIBlocks.FIRECLAY.get(), block -> createSilkTouchDispatchTable(
                block,
                applyExplosionDecay(
                        block,
                        LootItem.lootTableItem(CIBlocks.FIRECLAY.get())
                                .apply(SetItemCountFunction.setCount(ConstantValue.exactly(4)))
                )
        ));
    }

    @Override
    protected Iterable<Block> getKnownBlocks() {
        return (Iterable<Block>) CIBlocks.BLOCKS.getEntries()
                .stream()
                .map(DeferredHolder::value)
                .toList();
    }

}
