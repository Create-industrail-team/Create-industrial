package net.createindustrialteam.createindustrial.data.blocks;

import net.createindustrialteam.createindustrial.CIBlocks;
import net.createindustrialteam.createindustrial.CIItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.lang.reflect.Array;
import java.util.Set;
import java.util.Vector;

public class CIBlockLootProvider extends BlockLootSubProvider {

    public CIBlockLootProvider(HolderLookup.Provider registries) {
        super(Set.of(), FeatureFlags.REGISTRY.allFlags(), registries);
    }



    Set<Block> customBlockDrops = Set.of(CIBlocks.FIRECLAY.get());

    @Override
    protected void generate() {

        for (Block block : getKnownBlocks()) {
            if (!customBlockDrops.contains(block)) {
                add(block, this::createSingleItemTable);
            }
        }

        add(CIBlocks.FIRECLAY.get(), block -> createSilkTouchDispatchTable(
                block,
                applyExplosionDecay(
                        block,
                        LootItem.lootTableItem(CIItems.FIRECLAY_BALL.get())
                                .apply(SetItemCountFunction.setCount(ConstantValue.exactly(4)))
                )
        ));
    }

    @Override
    protected Iterable<Block> getKnownBlocks() {
        return (Iterable<Block>) CIBlocks.BLOCKS.getEntries()
                .stream()
                .map(DeferredHolder::value)
                .filter(block -> block.getLootTable() != BuiltInLootTables.EMPTY)
                .toList();
    }

}
