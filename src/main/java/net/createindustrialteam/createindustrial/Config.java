package net.createindustrialteam.createindustrial;

import java.util.List;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.common.ModConfigSpec;

public class Config {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.BooleanValue LOG_DIRT_BLOCK = BUILDER
            .comment("Whether to log the dirt block on common setup")
            .define("logDirtBlock", true);

    public static final ModConfigSpec.IntValue MAGIC_NUMBER = BUILDER
            .comment("A magic number")
            .defineInRange("magicNumber", 42, 0, Integer.MAX_VALUE);

    public static final ModConfigSpec.ConfigValue<String> MAGIC_NUMBER_INTRODUCTION = BUILDER
            .comment("What you want the introduction message to be for the magic number")
            .define("magicNumberIntroduction", "The magic number is... ");

    // a list of strings that are treated as resource locations for items
    public static final ModConfigSpec.ConfigValue<List<? extends String>> ITEM_STRINGS = BUILDER
            .comment("A list of items to log on common setup.")
            .defineListAllowEmpty("items", List.of("minecraft:iron_ingot"), () -> "", Config::validateItemName);

    public static final ModConfigSpec.IntValue MAX_WELD_SPAN = BUILDER
            .comment("Maximum blocks allowed along any one axis of a weld selection.")
            .defineInRange("welder.maxAxisSpan", 16, 2, 32);

    public static final ModConfigSpec.IntValue MAX_WELD_REACH = BUILDER
            .comment("Maximum distance between the two corners of a weld selection, in blocks.")
            .defineInRange("welder.maxCornerDistance", 24, 2, 32);

    public static final ModConfigSpec.IntValue BLAST_SMOKE = BUILDER
            .comment("Particles per smoke burst for an active blast furnace. 0 disables the main plume.")
            .defineInRange("foundry.smokeParticles", 8, 0, 24);

    public static final ModConfigSpec.DoubleValue WIND_PLAINS = windMultiplier("plains", 1.0);
    public static final ModConfigSpec.DoubleValue WIND_MOUNTAINS = windMultiplier("mountains", 1.3);
    public static final ModConfigSpec.DoubleValue WIND_OCEAN = windMultiplier("ocean", 1.15);
    public static final ModConfigSpec.DoubleValue WIND_FOREST = windMultiplier("forest", 0.65);
    public static final ModConfigSpec.DoubleValue WIND_OTHER = windMultiplier("other", 0.8);
    public static final ModConfigSpec.IntValue WIND_LOW_HEIGHT = BUILDER
            .comment("Altitude at or below which the low wind factor applies.")
            .defineInRange("wind.lowHeight", 48, -64, 319);
    public static final ModConfigSpec.IntValue WIND_HIGH_HEIGHT = BUILDER
            .comment("Altitude at or above which the high wind factor applies; must exceed lowHeight.")
            .defineInRange("wind.highHeight", 192, -63, 320);
    public static final ModConfigSpec.DoubleValue WIND_LOW_FACTOR = BUILDER
            .defineInRange("wind.lowHeightFactor", 0.65, 0.0, 2.0);
    public static final ModConfigSpec.DoubleValue WIND_HIGH_FACTOR = BUILDER
            .defineInRange("wind.highHeightFactor", 1.25, 0.0, 2.0);
    public static final ModConfigSpec.IntValue WIND_MAX_RPM = BUILDER
            .comment("Absolute industrial windmill speed limit. Create capacity is multiplied by RPM once.")
            .defineInRange("wind.maxRpm", 64, 1, 64);
    public static final ModConfigSpec.IntValue WIND_CHECK_TICKS = BUILDER
            .comment("Ticks between server-side biome/altitude checks; rotor blocks are counted only on attachment.")
            .defineInRange("wind.checkTicks", 40, 20, 60);
    public static final ModConfigSpec.BooleanValue WIND_DISABLE_CEILING = BUILDER
            .comment("Disable industrial wind generation in dimensions with a ceiling, including the Nether.")
            .define("wind.disableInCeilingDimensions", true);

    private static ModConfigSpec.DoubleValue windMultiplier(String biome, double value) {
        return BUILDER.defineInRange("wind.biome." + biome, value, 0.0, 2.0);
    }

    static final ModConfigSpec SPEC = BUILDER.build();

    private static boolean validateItemName(final Object obj) {
        return obj instanceof String itemName && BuiltInRegistries.ITEM.containsKey(ResourceLocation.parse(itemName));
    }
}
