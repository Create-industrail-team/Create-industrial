package net.createindustrialteam.createindustrial.data.worldgen.ore;





import net.createindustrialteam.createindustrial.CIBlocks;
import net.createindustrialteam.createindustrial.CreateIndustrial;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.DiskConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration;
import net.minecraft.world.level.levelgen.feature.stateproviders.RuleBasedBlockStateProvider;
import net.minecraft.world.level.levelgen.structure.templatesystem.RuleTest;
import net.minecraft.world.level.levelgen.structure.templatesystem.TagMatchTest;

import java.util.List;

public class CIConfiguredFeatures {
    protected static ResourceKey<ConfiguredFeature<?, ?>> OVERWORLD_BAUXITE_ORE_GEN = createKey("overworld_bauxite_ore");
    protected static ResourceKey<ConfiguredFeature<?, ?>> OVERWORLD_FIRECLAY_DISC = createKey("overworld_fireclay_disc");


    public static void bootstrap(BootstrapContext<ConfiguredFeature<?,?>> context) {
        RuleTest stoneReplacable = new TagMatchTest(BlockTags.STONE_ORE_REPLACEABLES);
        RuleTest deepslateReplacable = new TagMatchTest(BlockTags.DEEPSLATE_ORE_REPLACEABLES);

        List<OreConfiguration.TargetBlockState> bauxOre =
                List.of(OreConfiguration.target(stoneReplacable, CIBlocks.BAUXITE_ORE.get().defaultBlockState()),
                        OreConfiguration.target(deepslateReplacable, CIBlocks.BAUXITE_ORE.get().defaultBlockState()));


        register(context, OVERWORLD_FIRECLAY_DISC, Feature.DISK, new DiskConfiguration(
                RuleBasedBlockStateProvider.simple(CIBlocks.FIRECLAY.get()),
                BlockPredicate.matchesBlocks(List.of(Blocks.DIRT, Blocks.CLAY)),
                UniformInt.of(2, 3),
                1
        ));

        register(context, OVERWORLD_BAUXITE_ORE_GEN, Feature.ORE, new OreConfiguration(bauxOre, 20));
    }

    private static ResourceKey<ConfiguredFeature<?, ?>> createKey(String name) {
        return ResourceKey.create(Registries.CONFIGURED_FEATURE, ResourceLocation.fromNamespaceAndPath(CreateIndustrial.MODID, name));
    }

    private static  <FC extends FeatureConfiguration, F extends Feature<FC>>
    void register(BootstrapContext<ConfiguredFeature<?, ?>> context, ResourceKey<ConfiguredFeature<?,?>>
            key, F feature, FC config) {
        context.register(key, new ConfiguredFeature<>(feature, config));
    }
}
