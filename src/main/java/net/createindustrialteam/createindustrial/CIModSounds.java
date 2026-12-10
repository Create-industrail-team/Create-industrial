package net.createindustrialteam.createindustrial;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.JukeboxSong;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class CIModSounds {


    public static final DeferredRegister<SoundEvent> SOUND_EVENTS =
            DeferredRegister.create(BuiltInRegistries.SOUND_EVENT, CreateIndustrial.MODID);


    public static final Supplier<SoundEvent> TERRA_SONG = registerSoundEvent("terra_song");
    public static final ResourceKey<JukeboxSong> TERRA_SONG_KEY =  createSong("terra_song");

    private static Supplier<SoundEvent> registerSoundEvent(String name){
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(CreateIndustrial.MODID, name);
        return SOUND_EVENTS.register(name,()->SoundEvent.createVariableRangeEvent(id));
    }
    public static ResourceKey<JukeboxSong> createSong(String name) {
        return ResourceKey.create(Registries.JUKEBOX_SONG, ResourceLocation.fromNamespaceAndPath(CreateIndustrial.MODID, name));
    }


    public static final DeferredHolder<SoundEvent, SoundEvent> LASER_ENGRAVER_SOUND = SOUND_EVENTS.register(
            "laser_engraver_sound", // must match the resource location on the next line
            () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(CreateIndustrial.MODID, "laser_engraver_sound"))
    );

}