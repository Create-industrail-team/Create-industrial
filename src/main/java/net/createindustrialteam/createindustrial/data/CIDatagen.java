package net.createindustrialteam.createindustrial.data;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.simibubi.create.Create;
import com.simibubi.create.foundation.utility.FilesHelper;
import net.createindustrialteam.createindustrial.CreateIndustrial;
import net.createindustrialteam.createindustrial.data.blocks.CIBlockDataGen;
import net.createindustrialteam.createindustrial.data.blocks.CIBlockTagsProvider;
import net.createindustrialteam.createindustrial.data.items.CIItemDataGen;
import net.createindustrialteam.createindustrial.data.items.CIItemTagsProvider;
import net.createindustrialteam.createindustrial.data.recipe.CIRecipeProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.BlockTags;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.data.event.GatherDataEvent;

import java.awt.*;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;

public class CIDatagen {
    public static void gatherDataHighPriority(GatherDataEvent event ) {
        System.out.println("AHHHHH");
        if (event.getMods().contains(CreateIndustrial.MODID))
            addExtraRegistrateData();
    }

    public static void gatherData(GatherDataEvent event) {
        System.out.println("Attempt Create Industrial Datagen");

        if (!event.getMods().contains(CreateIndustrial.MODID))
            return;

        System.out.println("Create Industrial: Datagen");

        DataGenerator generator = event.getGenerator();
        PackOutput output = generator.getPackOutput();
        CompletableFuture<HolderLookup.Provider> lookupProvider = event.getLookupProvider();
        ExistingFileHelper existingFileHelper = event.getExistingFileHelper();

        System.out.println("Create Industrial: Loading sounds");

        generator.addProvider(
                event.includeClient(),
                new CISoundProvider(output, existingFileHelper)
        );


        System.out.println("Create Industrial: Loading blocks");
        generator.addProvider(
                event.includeClient(),
                new CIBlockDataGen(
                        generator.getPackOutput(),
                        event.getExistingFileHelper()
                )
        );
        System.out.println("Create Industrial: Finished Loading Blocks");


        System.out.println("Create Industrial: Loading BlockTags");
        CIBlockTagsProvider blockTagsProvider = new CIBlockTagsProvider(
                        generator.getPackOutput(),
                        event.getLookupProvider(),
                        event.getExistingFileHelper()
        );

        generator.addProvider(event.includeServer(), blockTagsProvider);


        System.out.println("Create Industrial: Finished Loading BlockTags");

        System.out.println("Create Industrial: Item loading");
        generator.addProvider(
                event.includeServer(),
                new CIItemDataGen(output, CreateIndustrial.MODID, existingFileHelper)
        );


        System.out.println("Create Industrial: Creating Recipes");
        generator.addProvider(event.includeServer(), new CIItemTagsProvider(output, lookupProvider, blockTagsProvider.contentsGetter(), existingFileHelper));


        if (event.includeServer()) {
            System.out.println("Create Industrial: Load Recipes");
            CIRecipeProvider.registerAllProcessing(generator, output, lookupProvider);
            System.out.println("Create Industrial: Finished Loading Recipes");
        }


        System.out.println("Create Industrial: Advancements");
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
