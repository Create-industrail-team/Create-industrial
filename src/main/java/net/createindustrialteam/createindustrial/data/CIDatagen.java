package net.createindustrialteam.createindustrial.data;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.simibubi.create.foundation.utility.FilesHelper;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;
import net.createindustrialteam.createindustrial.CreateIndustrial;
import net.createindustrialteam.createindustrial.data.blocks.CIBlockDataGen;
import net.createindustrialteam.createindustrial.data.blocks.CIBlockTagsProvider;
import net.createindustrialteam.createindustrial.data.items.CIItemDataGen;
import net.createindustrialteam.createindustrial.data.items.CIItemTagsProvider;
import net.createindustrialteam.createindustrial.data.recipe.CICraftingRecipeGen;
import net.createindustrialteam.createindustrial.data.recipe.CIRecipeProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.data.event.GatherDataEvent;

public class CIDatagen {
    public static void gatherDataHighPriority(GatherDataEvent event ) {
        if (event.getMods().contains(CreateIndustrial.MODID))
            addExtraRegistrateData();
    }

    public static void gatherData(GatherDataEvent event) {

        if (!event.getMods().contains(CreateIndustrial.MODID))
            return;

        DataGenerator generator = event.getGenerator();
        PackOutput output = generator.getPackOutput();
        CompletableFuture<HolderLookup.Provider> lookupProvider = event.getLookupProvider();
        ExistingFileHelper existingFileHelper = event.getExistingFileHelper();

        generator.addProvider(
                event.includeClient(),
                new CISoundProvider(output, existingFileHelper)
        );

        generator.addProvider(
                event.includeClient(),
                new CIBlockDataGen(
                        generator.getPackOutput(),
                        event.getExistingFileHelper()
                )
        );

        CIBlockTagsProvider blockTagsProvider = new CIBlockTagsProvider(
                        generator.getPackOutput(),
                        event.getLookupProvider(),
                        event.getExistingFileHelper()
        );

        generator.addProvider(event.includeServer(), blockTagsProvider);

        generator.addProvider(
                event.includeServer(),
                new CIItemDataGen(output, CreateIndustrial.MODID, existingFileHelper)
        );

        generator.addProvider(event.includeServer(), new CIItemTagsProvider(output, lookupProvider, blockTagsProvider.contentsGetter(), existingFileHelper));

        if (event.includeServer()) {
            generator.addProvider(true, new CICraftingRecipeGen(output, lookupProvider));
            CIRecipeProvider.registerAllProcessing(generator, output, lookupProvider);
        }

        generator.addProvider(
                event.includeServer(),
                new CIAdvancementDatagen(output, lookupProvider, existingFileHelper));

    }

    private static void addExtraRegistrateData() {

    }

    private static void provideDefaultLang(String fileName, BiConsumer<String, String> consumer) {
        String path = "assets/create/lang/default/" + fileName + ".json";
        JsonElement jsonElement = FilesHelper.loadJsonResource(path);
        if (jsonElement == null) {
            throw new IllegalStateException(String.format("Could not find defualt lang file: %s", path));
        }
        JsonObject jsonObject = jsonElement.getAsJsonObject();
        for (Map.Entry<String, JsonElement> entry : jsonObject.entrySet()) {
            String key = entry.getKey();
        }
    }
}
