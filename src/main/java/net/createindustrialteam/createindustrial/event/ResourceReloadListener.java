package net.createindustrialteam.createindustrial.event;

import net.createindustrialteam.createindustrial.sound.CISoundScapes;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;

public class ResourceReloadListener implements ResourceManagerReloadListener {
    @Override
    public void onResourceManagerReload(ResourceManager resourceManager) {
        CISoundScapes.invalidateAll();
    }
}
