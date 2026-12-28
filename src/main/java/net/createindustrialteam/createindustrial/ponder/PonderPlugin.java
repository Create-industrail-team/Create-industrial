package net.createindustrialteam.createindustrial.ponder;

import net.createindustrialteam.createindustrial.CIBlocks;
import net.createindustrialteam.createindustrial.CIItems;
import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.minecraft.resources.ResourceLocation;

public class PonderPlugin implements net.createmod.ponder.api.registration.PonderPlugin {

    @Override
    public String getModId() {
        return "createindustrial";
    }

    @Override
    public void registerScenes(
            PonderSceneRegistrationHelper<ResourceLocation> helper) {

        helper.forComponents( CIItems.WELDER.getId())
        .addStoryBoard(
                "welder_intro",
                WelderPonderScenes::intro
        );

        helper.forComponents(CIBlocks.MECHANICAL_SPOUT.getId()).
                addStoryBoard("mechanical_spout",
                        MechSpoutPonderScenes::intro);

        helper.forComponents(CIBlocks.LASER_ENGRAVER.getId()).addStoryBoard("laser_engraver/scene1", LaserEngraverScenes::first);
    }
}