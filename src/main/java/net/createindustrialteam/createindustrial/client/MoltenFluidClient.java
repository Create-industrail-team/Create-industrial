package net.createindustrialteam.createindustrial.client;

import net.createindustrialteam.createindustrial.CreateIndustrial;
import net.createindustrialteam.createindustrial.foundry.ModMoltenFluids;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

/** Fluid rendering for Create pipes, using stable Minecraft atlas sprites. */
@EventBusSubscriber(modid = CreateIndustrial.MODID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class MoltenFluidClient {
    private MoltenFluidClient() {}
    @SubscribeEvent public static void register(RegisterClientExtensionsEvent event) {
        add(event,ModMoltenFluids.SLAG_TYPE.get(),0xFFA97140);
        for (var metal : net.createindustrialteam.createindustrial.foundry.MoltenMetal.values())
            if (metal != net.createindustrialteam.createindustrial.foundry.MoltenMetal.NONE)
                add(event,ModMoltenFluids.typeOf(metal),0xFF000000 | metal.color());
    }
    private static void add(RegisterClientExtensionsEvent event, net.neoforged.neoforge.fluids.FluidType type, int tint) {
        event.registerFluidType(new IClientFluidTypeExtensions() {
            @Override public ResourceLocation getStillTexture() {
                return ResourceLocation.withDefaultNamespace("block/lava_still");
            }
            @Override public ResourceLocation getFlowingTexture() {
                return ResourceLocation.withDefaultNamespace("block/lava_flow");
            }
            @Override public int getTintColor() { return tint; }
        }, type);
    }
}
