package net.createindustrialteam.createindustrial;

import com.simibubi.create.content.fluids.spout.SpoutBlockEntity;
import net.createindustrialteam.createindustrial.blocks.mechanical_spout.MechanicalSpoutBlockEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

@EventBusSubscriber
public class CommonEvents {
    @net.neoforged.bus.api.SubscribeEvent
    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        MechanicalSpoutBlockEntity.registerCapabilities(event);

        System.out.println("REGISTER EVENTS IS WORKING");
    }


    /*@EventBusSubscriber
    public static class ModBusEvents {
    }*/
}
