package net.createindustrialteam.createindustrial.data;

import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import net.createindustrialteam.createindustrial.CreateIndustrial;
import net.createindustrialteam.createindustrial.data.blocks.CIBlockDataGen;
import net.createindustrialteam.createindustrial.data.blocks.CIBlockLootProvider;
import net.createindustrialteam.createindustrial.data.blocks.CIBlockTagsProvider;
import net.createindustrialteam.createindustrial.data.items.CIItemDataGen;
import net.createindustrialteam.createindustrial.data.items.CIItemTagsProvider;
import net.createindustrialteam.createindustrial.data.recipe.CICraftingRecipeGen;
import net.createindustrialteam.createindustrial.data.recipe.CIRecipeProvider;
import net.createindustrialteam.createindustrial.data.worldgen.CIWorldGenProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSet;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.data.event.GatherDataEvent;

public class CIDatagen {

    public static void gatherData(GatherDataEvent event) {
        if (!event.getMods().contains(CreateIndustrial.MODID))
            return;

        DataGenerator generator = event.getGenerator();
        PackOutput output = generator.getPackOutput();
        CompletableFuture<HolderLookup.Provider> lookupProvider = event.getLookupProvider();
        ExistingFileHelper existingFileHelper = event.getExistingFileHelper();

        generator.addProvider(event.includeClient(), new CISoundProvider(output, existingFileHelper));
        generator.addProvider(event.includeClient(), new CIBlockDataGen(output, existingFileHelper));
        generator.addProvider(event.includeClient(), new CIItemDataGen(output, CreateIndustrial.MODID, existingFileHelper));
        generator.addProvider(event.includeServer(), new CIWorldGenProvider(output, lookupProvider));
        /*
        generator.addProvider(
                event.includeServer(),
                new LootTableProvider(
                        output,
                        Set.of(),
                        List.of(new LootTableProvider.SubProviderEntry(
                                CIBlockLootProvider::new,
                                LootContextParamSets.BLOCK
                        )),
                        lookupProvider
                )
        );
*/
        if (!event.includeServer()) return;

        var blockTags = new CIBlockTagsProvider(output, lookupProvider, existingFileHelper);
        generator.addProvider(true, blockTags);
        generator.addProvider(true, new CIItemTagsProvider(
                output, lookupProvider, blockTags.contentsGetter(), existingFileHelper));
        generator.addProvider(true, new CICraftingRecipeGen(output, lookupProvider));
        CIRecipeProvider.registerAllProcessing(generator, output, lookupProvider);
        generator.addProvider(true, new CIAdvancementDatagen(output, lookupProvider, existingFileHelper));
    }
}
