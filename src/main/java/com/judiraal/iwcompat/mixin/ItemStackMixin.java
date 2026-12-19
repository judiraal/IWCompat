package com.judiraal.iwcompat.mixin;

import com.judiraal.iwcompat.IWDataComponents;
import com.judiraal.iwcompat.metallurgy.HotIronBloomItem;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Heat is deliberately ignored only for hot-bloom stack compatibility. When
 * two otherwise identical stacks meet, both inherit the later deadline so the
 * merged stack tells one coherent "reignited by the hotter blooms" story.
 */
@Mixin(ItemStack.class)
public abstract class ItemStackMixin {
    @Inject(
            method = "isSameItemSameComponents",
            at = @At("HEAD"),
            cancellable = true
    )
    private static void iwcompat$mergeHotBloomDeadlines(
            ItemStack first,
            ItemStack second,
            CallbackInfoReturnable<Boolean> callback
    ) {
        if (!(first.getItem() instanceof HotIronBloomItem)
                || !(second.getItem() instanceof HotIronBloomItem)
                || (HotIronBloomItem.coolAt(first) == Long.MIN_VALUE
                        && HotIronBloomItem.coolAt(second) == Long.MIN_VALUE)) {
            return;
        }
        ItemStack firstWithoutHeat = first.copy();
        ItemStack secondWithoutHeat = second.copy();
        firstWithoutHeat.remove(IWDataComponents.COOL_AT.get());
        secondWithoutHeat.remove(IWDataComponents.COOL_AT.get());
        if (!ItemStack.isSameItemSameComponents(firstWithoutHeat, secondWithoutHeat)) {
            return;
        }
        long deadline = Math.max(
                HotIronBloomItem.coolAt(first),
                HotIronBloomItem.coolAt(second)
        );
        first.set(IWDataComponents.COOL_AT.get(), deadline);
        second.set(IWDataComponents.COOL_AT.get(), deadline);
        callback.setReturnValue(true);
    }
}
