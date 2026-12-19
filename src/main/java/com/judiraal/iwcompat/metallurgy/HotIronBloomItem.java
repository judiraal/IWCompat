package com.judiraal.iwcompat.metallurgy;

import com.judiraal.iwcompat.IWDataComponents;
import com.judiraal.iwcompat.IWItems;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/**
 * A bloom that remains workable briefly after leaving a hot primitive smelter.
 * The absolute deadline is stack data so splitting preserves heat and combining
 * stacks can deliberately keep the later ("reignited") deadline.
 */
public final class HotIronBloomItem extends Item {
    public static final long WORKABLE_TICKS = 1_200L;
    public static final int REHEAT_TEMPERATURE = 1_100;

    public HotIronBloomItem(Properties properties) {
        super(properties);
    }

    public static long coolAt(ItemStack stack) {
        Long deadline = stack.get(IWDataComponents.COOL_AT.get());
        return deadline == null ? Long.MIN_VALUE : deadline;
    }

    public static void refresh(ItemStack stack, long gameTime) {
        stack.set(IWDataComponents.COOL_AT.get(), gameTime + WORKABLE_TICKS);
    }

    public static void initializeIfMissing(ItemStack stack, long gameTime) {
        if (coolAt(stack) == Long.MIN_VALUE) {
            refresh(stack, gameTime);
        }
    }

    public static boolean isExpired(ItemStack stack, long gameTime) {
        long deadline = coolAt(stack);
        return deadline != Long.MIN_VALUE && gameTime >= deadline;
    }

    public static ItemStack cooledCopy(ItemStack hot) {
        ItemStack cooled = new ItemStack(net.minecraft.world.item.Items.AIR);
        var cooledItem = net.minecraft.core.registries.BuiltInRegistries.ITEM
                .get(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("ytech", "iron_bloom"));
        if (cooledItem == net.minecraft.world.item.Items.AIR) {
            return hot;
        }
        cooled = hot.transmuteCopy(cooledItem, hot.getCount());
        cooled.remove(IWDataComponents.COOL_AT.get());
        return cooled;
    }

    public static void tickDroppedBloom(Entity entity) {
        if (!(entity instanceof ItemEntity itemEntity)
                || entity.level().isClientSide
                || !itemEntity.getItem().is(IWItems.HOT_IRON_BLOOM)) {
            return;
        }
        ItemStack stack = itemEntity.getItem();
        initializeIfMissing(stack, entity.level().getGameTime());
        if (isExpired(stack, entity.level().getGameTime())) {
            itemEntity.setItem(cooledCopy(stack));
        }
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
        if (level.isClientSide || !(entity instanceof Player player)) {
            return;
        }
        initializeIfMissing(stack, level.getGameTime());
        if (isExpired(stack, level.getGameTime())) {
            player.getInventory().setItem(slotId, cooledCopy(stack));
        }
    }

    @Override
    public void appendHoverText(
            ItemStack stack,
            TooltipContext context,
            List<Component> tooltip,
            TooltipFlag flag
    ) {
        tooltip.add(Component.translatable("tooltip.immersivewilderness.hot_iron_bloom.workable")
                .withStyle(ChatFormatting.GOLD));
        tooltip.add(Component.translatable("tooltip.immersivewilderness.hot_iron_bloom.reheat")
                .withStyle(ChatFormatting.DARK_GRAY));
        super.appendHoverText(stack, context, tooltip, flag);
    }
}
