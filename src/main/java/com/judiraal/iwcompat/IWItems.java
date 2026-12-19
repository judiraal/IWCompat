package com.judiraal.iwcompat;

import com.judiraal.iwcompat.metallurgy.HotIronBloomItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class IWItems {
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems("immersivewilderness");
    public static final DeferredItem<BlockItem> RETORT_BANK =
            ITEMS.registerSimpleBlockItem(IWBlocks.RETORT_BANK);
    public static final DeferredItem<Item> ZINC_CALCINE = ITEMS.registerSimpleItem("zinc_calcine");
    public static final DeferredItem<Item> HOT_IRON_BLOOM = ITEMS.registerItem(
            "hot_iron_bloom",
            HotIronBloomItem::new,
            new Item.Properties()
    );
    public static final DeferredItem<Item> UNFIRED_CERAMIC_RETORT =
            ITEMS.registerSimpleItem("unfired_zinc_retort");
    public static final DeferredItem<BlockItem> CERAMIC_RETORT = ITEMS.registerItem(
            "zinc_retort",
            properties -> new BlockItem(IWBlocks.CERAMIC_RETORT.get(), properties),
            new Item.Properties().durability(8)
    );

    private IWItems() {
    }

    public static void register(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
    }
}
