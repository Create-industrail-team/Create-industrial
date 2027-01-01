package net.createindustrialteam.createindustrial.data.worldgen.ore;

import net.createindustrialteam.createindustrial.CreateIndustrial;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.placement.*;
import net.minecraft.world.level.material.Fluids;

import java.util.List;


public class CIPlacedFeatures {
    public static ResourceKey<PlacedFeature> BAUXITE_ORE = createKey("bauxite_ore");
    public static ResourceKey<PlacedFeature> FIRECLAY_DISC = createKey("fireclay_disc");

    public static void bootstrap(BootstrapContext<PlacedFeature> context) {
        HolderGetter<ConfiguredFeature<?, ?>> configuredFeatures = context.lookup(Registries.CONFIGURED_FEATURE);

        Holder<ConfiguredFeature<?, ?>> BauxiteHolder =
                configuredFeatures.getOrThrow(CIConfiguredFeatures.OVERWORLD_BAUXITE_ORE_GEN);
        Holder<ConfiguredFeature<?,?>> FireclayHolder = configuredFeatures.getOrThrow(CIConfiguredFeatures.OVERWORLD_FIRECLAY_DISC);

        register(context, BAUXITE_ORE, BauxiteHolder,
                CIOrePlacement.rareOrePlacements(5,
                        HeightRangePlacement.uniform(VerticalAnchor.absolute(0), VerticalAnchor.absolute(40))));

        register(context, FIRECLAY_DISC, FireclayHolder, List.of(
                InSquarePlacement.spread(),
                PlacementUtils.HEIGHTMAP_TOP_SOLID,
                BlockPredicateFilter.forPredicate(BlockPredicate.matchesFluids(Fluids.WATER)),
                BiomeFilter.biome()
        ));


    }


    private static ResourceKey<PlacedFeature> createKey(String name) {
        return ResourceKey.create(Registries.PLACED_FEATURE, ResourceLocation.fromNamespaceAndPath(CreateIndustrial.MODID, name));
    }

    private static void register(BootstrapContext<PlacedFeature> context, ResourceKey<PlacedFeature> key, Holder<ConfiguredFeature<?, ?>> feature, List<PlacementModifier> placementModifiers) {
        context.register(key, new PlacedFeature(feature, placementModifiers));
    }
}