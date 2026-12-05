package net.createindustrialteam.createindustrial.client;

import net.createindustrialteam.createindustrial.CreateIndustrial;
import net.createindustrialteam.createindustrial.network.IndustrialNetwork;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.fml.common.EventBusSubscriber;

/** Event subscriber, NOT a second @Mod entry point. Runs on physical clients only. */
@EventBusSubscriber(modid = CreateIndustrial.MODID, value = Dist.CLIENT)
public final class IndustrialClient {
    private static boolean initialized;
    private IndustrialClient() {}

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        if (!initialized) {
            IndustrialNetwork.setVisualReceiver(WelderSelectionClient::accept);
            initialized = true;
        }
        WelderInputClient.onClientTick(event);
        WelderSelectionClient.onClientTick(event);
        WeldedMachineOutlinesClient.onClientTick(event);
    }
    @SubscribeEvent
    public static void useKey(InputEvent.InteractionKeyMappingTriggered event) {
        WelderInputClient.onUseKey(event);
    }
}
