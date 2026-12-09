package net.createindustrialteam.createindustrial.data;


import net.createindustrialteam.createindustrial.CISoundsClass;
import net.createindustrialteam.createindustrial.CreateIndustrial;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.common.data.SoundDefinition;
import net.neoforged.neoforge.common.data.SoundDefinitionsProvider;

public class CISoundProvider extends SoundDefinitionsProvider {

    public CISoundProvider(PackOutput output, ExistingFileHelper existingFileHelper) {

        super(output, CreateIndustrial.MODID, existingFileHelper);
    }

    @Override
    public void registerSounds() {
        // Accepts a Supplier<SoundEvent>, a SoundEvent, or a ResourceLocation as the first parameter.
        /*add(CISoundsClass.LASER_ENGRAVER_SOUND, SoundDefinition.definition()
                // Add sound objects to the sound definition. Parameter is a vararg.
                .with(
                        // Accepts either a string or a ResourceLocation as the first parameter.
                        // The second parameter can be either SOUND or EVENT, and can be omitted if the former.
                        // A type of SOUND refer to the "file" type mentioned previously
                        sound("createindustrial:laser_engraver_sound", SoundDefinition.SoundType.SOUND)
                                // Sets the volume. Also has a double counterpart.
                                .volume(0.8f)
                                // Sets the pitch. Also has a double counterpart.
                                .pitch(1.2f)
                                // Sets the weight.
                                .weight(2)
                                // Sets the attenuation distance.
                                .attenuationDistance(8)
                                // Enables streaming.
                                // Also has a parameterless overload that defers to stream(true).
                                .stream(true)
                                // Enables preloading.
                                // Also has a parameterless overload that defers to preload(true).
                                .preload(true)
                )
                // Sets the subtitle.
                .subtitle("sound.createindustrial.laser_engraver_sound")
                // Enables replacing.
                .replace(true)
        );*/
    }
}
