package net.createindustrialteam.createindustrial.network;

import java.util.function.Consumer;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** The dedicated server never links a Minecraft client class. */
public final class IndustrialNetwork {
    private static Consumer<WelderFeedback> visualReceiver = ignored -> {};
    private IndustrialNetwork() {}
    public static void setVisualReceiver(Consumer<WelderFeedback> receiver) { visualReceiver = receiver; }
    public static void register(RegisterPayloadHandlersEvent event) {
        var registrar = event.registrar("15");
        registrar.playToServer(WelderClickRequest.TYPE, WelderClickRequest.CODEC,
                WelderClickRequest::receive);
        registrar.playToClient(WelderFeedback.TYPE, WelderFeedback.CODEC,
                (message, context) -> context.enqueueWork(() -> visualReceiver.accept(message)));
    }
}
