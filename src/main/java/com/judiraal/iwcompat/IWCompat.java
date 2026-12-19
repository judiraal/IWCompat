package com.judiraal.iwcompat;

import com.judiraal.iwcompat.metallurgy.HotIronBloomItem;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

@Mod("iwcompat")
public final class IWCompat {
    public static final ResourceLocation PERMISSIONS = ResourceLocation.parse("workshop:allowed");

    public IWCompat(IEventBus bus) {
        IWBlocks.register(bus);
        IWItems.register(bus);
        IWBlockEntities.register(bus);
        IWRecipes.register(bus);
        IWDataComponents.register(bus);
        bus.addListener(IWCompat::creativeTabs);
        NeoForge.EVENT_BUS.addListener((EntityTickEvent.Post e) -> HotIronBloomItem.tickDroppedBloom(e.getEntity()));
        NeoForge.EVENT_BUS.addListener(IWCompat::verifyInstallation);
        // Command storage survives restarts. Only accept permissions issued for this server session.
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, (ServerStartingEvent event) ->
                event.getServer().getCommandStorage().set(PERMISSIONS, new CompoundTag()));
    }

    private static void verifyInstallation(AddReloadListenerEvent event) {
        if (ModList.get().isLoaded("immersivewilderness")) return;
        // Reject incomplete pack data before a server can open and save a world with missing registries.
        event.addListener((ResourceManagerReloadListener) resources -> {
            if (resources.getResource(ResourceLocation.parse("workshop:tags/item/export.json")).isPresent()) {
                throw new IllegalStateException("Install IWCore before opening this Immersive Wilderness world");
            }
        });
    }

    private static void creativeTabs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.BUILDING_BLOCKS) {
            event.accept(IWItems.RETORT_BANK);
        } else if (event.getTabKey() == CreativeModeTabs.INGREDIENTS) {
            event.accept(IWItems.ZINC_CALCINE);
            event.accept(IWItems.HOT_IRON_BLOOM);
            event.accept(IWItems.UNFIRED_CERAMIC_RETORT);
            event.accept(IWItems.CERAMIC_RETORT);
        }
    }
}
