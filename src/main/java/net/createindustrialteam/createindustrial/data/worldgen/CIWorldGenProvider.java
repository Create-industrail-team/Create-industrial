package net.createindustrialteam.createindustrial.data.worldgen;



import net.createindustrialteam.createindustrial.CreateIndustrial;
import net.createindustrialteam.createindustrial.data.worldgen.ore.CIConfiguredFeatures;
import net.createindustrialteam.createindustrial.data.worldgen.ore.CIPlacedFeatures;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.DatapackBuiltinEntriesProvider;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.Set;
import java.util.concurrent.CompletableFuture;

public class CIWorldGenProvider extends DatapackBuiltinEntriesProvider {
    public CIWorldGenProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries, new RegistrySetBuilder()
                        .add(Registries.CONFIGURED_FEATURE, CIConfiguredFeatures::bootstrap)
                        .add(Registries.PLACED_FEATURE, CIPlacedFeatures::bootstrap)
                        .add(NeoForgeRegistries.Keys.BIOME_MODIFIERS, CIBiomeModifierProvider::bootstrap),
                Set.of(CreateIndustrial.MODID));
    }
}
