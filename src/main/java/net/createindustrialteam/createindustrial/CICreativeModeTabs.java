package net.createindustrialteam.createindustrial;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.awt.*;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Supplier;

public class CICreativeModeTabs {
    public static final DeferredRegister<CreativeModeTab> CI_CREATIVE_MOD_TAB =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, CreateIndustrial.MODID);

    public static final Supplier<CreativeModeTab> CREATE_INDUSTRIAL_TAB = CI_CREATIVE_MOD_TAB.register("create_industrial_tab",
            () -> CreativeModeTab.builder()
                    .icon(() -> new ItemStack(CIItems.STEEL_INGOT.get()))
                    .title(Component.translatable("creativetab.createindustrial.create_industrial"))
                    .displayItems((itemDisplayParameters, output) -> {

                        Set<Item> registeredItems = new HashSet<>();

                        CIItems.ITEMS.getEntries().forEach(entry -> {
                            Item item = entry.get();
                            if (item != Items.AIR && registeredItems.add(item)) {
                                output.accept(item);
                                System.out.println("Registered Item: " + item);
                            }
                        });

                        CIBlocks.BLOCKS.getEntries().forEach(entry -> {
                            Item blockItem = entry.get().asItem();
                            if (blockItem != Items.AIR && registeredItems.add(blockItem)) {
                                output.accept(blockItem);
                            }
                            System.out.println("Registered BlockItem: " + blockItem);
                        });
                    })
                    .build());


    public static void register(IEventBus eventBus) {
        CI_CREATIVE_MOD_TAB.register(eventBus);
    }
}