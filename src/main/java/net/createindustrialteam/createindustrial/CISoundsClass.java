package net.createindustrialteam.createindustrial;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class CISoundsClass {


    public static final DeferredRegister<SoundEvent> SOUND_EVENTS =
            DeferredRegister.create(BuiltInRegistries.SOUND_EVENT, CreateIndustrial.MODID);

    public static final DeferredHolder<SoundEvent, SoundEvent> LASER_ENGRAVER_SOUND = SOUND_EVENTS.register(
            "laser_engraver_sound",
            () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(CreateIndustrial.MODID, "sound/machineSounds/laser_engraver_sound"))
    );

}