package net.createindustrialteam.createindustrial.event;

import net.createindustrialteam.createindustrial.CreateIndustrial;
import net.createindustrialteam.createindustrial.sound.CISoundScapes;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;

@EventBusSubscriber(modid = CreateIndustrial.MODID, value = Dist.CLIENT) //, bus = EventBusSubscriber.Bus.GAME
public class ClientEventHandler {
    @SubscribeEvent
    public static void tickSoundscapes(ClientTickEvent.Post event) {
        CISoundScapes.tick();
    }

    @EventBusSubscriber(value = Dist.CLIENT) //, bus = EventBusSubscriber.Bus.MOD
    public static class ModBusEvents {
        @SubscribeEvent
        public static void registerReloadListener(RegisterClientReloadListenersEvent event) {
            event.registerReloadListener(new ResourceReloadListener());
        }
    }
}
