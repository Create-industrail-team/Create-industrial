package net.createindustrialteam.createindustrial.data;

import net.createindustrialteam.createindustrial.CIModSounds;
import net.createindustrialteam.createindustrial.CreateIndustrial;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.common.data.SoundDefinition;
import net.neoforged.neoforge.common.data.SoundDefinitionsProvider;

public class CISoundProvider extends SoundDefinitionsProvider {
    public CISoundProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, CreateIndustrial.MODID, existingFileHelper);
    }

    @Override
    public void registerSounds() {
        add(CIModSounds.LASER_ENGRAVER_SOUND, SoundDefinition.definition()
                .subtitle("subtitles.createindustrial.laser_engraver_sound")
                .replace(true)
                .with(
                        sound(ResourceLocation.fromNamespaceAndPath(CreateIndustrial.MODID, "laser_engraver_sound"), SoundDefinition.SoundType.SOUND)
                                .volume(0.8f)
                                .pitch(1.2f)
                                .weight(2)
                                .attenuationDistance(8)
                                .stream(true)
                                .preload(true)
                )
        );
    }
}