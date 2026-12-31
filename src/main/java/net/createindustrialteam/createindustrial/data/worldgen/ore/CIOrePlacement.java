package net.createindustrialteam.createindustrial.data.worldgen.ore;


import net.minecraft.world.level.levelgen.placement.*;

        import java.util.List;

public class CIOrePlacement {

    private static List<PlacementModifier> orePlacements(PlacementModifier placementModifier, PlacementModifier second_placementModifier) {
        return List.of(placementModifier, InSquarePlacement.spread(), second_placementModifier, BiomeFilter.biome());
    }


    public static List<PlacementModifier> commonOrePlacements(int count, PlacementModifier placementModifier) {
        return orePlacements(CountPlacement.of(count), placementModifier);
    }

    public static List<PlacementModifier> rareOrePlacements(int count, PlacementModifier placementModifier) {
        return orePlacements(RarityFilter.onAverageOnceEvery(count), placementModifier);
    }
}