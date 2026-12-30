package net.createindustrialteam.createindustrial;

import com.mojang.logging.LogUtils;
import com.simibubi.create.foundation.data.CreateRegistrate;
import com.simibubi.create.foundation.item.ItemDescription;
import com.simibubi.create.foundation.item.KineticStats;
import com.simibubi.create.foundation.item.TooltipModifier;
import net.createindustrialteam.createindustrial.data.CIDatagen;
import net.createindustrialteam.createindustrial.data.recipe.CISuperPressureCuttingRecipeGen;
import net.createindustrialteam.createindustrial.data.recipe.gen.SuperPressureCuttingRecipeGen;
import net.createmod.catnip.lang.FontHelper;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.bus.api.SubscribeEvent;
import org.slf4j.Logger;

@Mod(CreateIndustrial.MODID)
public class CreateIndustrial {
    public static final String MODID = "createindustrial";
    public static final Logger LOGGER = LogUtils.getLogger();

    private static final CreateRegistrate REGISTRATE = CreateRegistrate.create(MODID)
            .setTooltipModifierFactory(item ->
                    new ItemDescription.Modifier(item, FontHelper.Palette.STANDARD_CREATE)
                            .andThen(TooltipModifier.mapNull(KineticStats.create(item)))
            );

    public CreateIndustrial(IEventBus eventBus, ModContainer modContainer) {
        onCtor(eventBus, modContainer);
    }

    public static void onCtor(IEventBus eventBus, ModContainer modContainer) {
        REGISTRATE.registerEventListeners(eventBus);

        CICreativeModeTabs.register(eventBus);
        CIBlocks.register(eventBus);
        CIItems.register(eventBus);
        CIBlockEntities.register(eventBus);
        CIRecipeTypes.register(eventBus);
        CISoundEvents.register(eventBus);

        eventBus.register(CIDataGenerators.class);

        eventBus.addListener(CreateIndustrial::commonSetup);
        eventBus.addListener(CreateIndustrial::addCreative);
        eventBus.addListener(EventPriority.HIGHEST, CIDatagen::gatherDataHighPriority);
        eventBus.addListener(EventPriority.LOWEST, CIDatagen::gatherData);

        //NeoForge.EVENT_BUS.register(CreateIndustrial);

        modContainer.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
    }

    public static CreateRegistrate registrate() {
        return REGISTRATE;
    }

    private static void commonSetup(FMLCommonSetupEvent event) {
        System.out.println("AHHHH");
    }


    private static void addCreative(BuildCreativeModeTabContentsEvent event) {
    }

    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {
    }

    public static ResourceLocation asResource(String path) {
        return ResourceLocation.fromNamespaceAndPath(MODID, path);
    }
}