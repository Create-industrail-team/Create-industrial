package net.createindustrialteam.createindustrial.data.blocks;

import net.createindustrialteam.createindustrial.CIBlocks;
import net.createindustrialteam.createindustrial.CIItems;
import net.minecraft.core.HolderLookup;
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
                        LootItem.lootTableItem(CIItems.FIRECLAY_BALL.get())
                                .apply(SetItemCountFunction.setCount(ConstantValue.exactly(4)))
                )
        ));
    }

    @Override
    protected Iterable<Block> getKnownBlocks() {
        return Set.of(CIBlocks.FIRECLAY.get());
    }
}
