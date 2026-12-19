package com.judiraal.iwcompat.mixin.compat;

import com.judiraal.iwcompat.IWItems;
import com.judiraal.iwcompat.metallurgy.HotIronBloomItem;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.IItemHandlerModifiable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(
        targets = "com.yanny.ytech.configuration.block_entity.AbstractPrimitiveMachineBlockEntity",
        remap = false
)
public abstract class YTechHotBloomMachineMixin {
    @Unique
    private static volatile Method iwcompat$getItemStackHandler;

    @Shadow
    private int leftBurningTime;

    @Shadow
    protected int temperature;

    @Inject(method = "tickServer", at = @At("TAIL"), require = 1)
    private void iwcompat$maintainBloomHeat(CallbackInfo callback) {
        BlockEntity machine = (BlockEntity) (Object) this;
        if (machine.getLevel() == null) {
            return;
        }
        IItemHandler items = iwcompat$itemHandler(machine);
        if (!(items instanceof IItemHandlerModifiable modifiable)) {
            throw new IllegalStateException(
                    "YTech primitive machine inventory is no longer modifiable; "
                            + "hot-bloom cooling cannot be enforced safely"
            );
        }
        long now = machine.getLevel().getGameTime();
        boolean supportsHeat = leftBurningTime > 0
                && temperature >= HotIronBloomItem.REHEAT_TEMPERATURE;
        for (int slot = 0; slot < items.getSlots(); slot++) {
            ItemStack stack = items.getStackInSlot(slot);
            if (!stack.is(IWItems.HOT_IRON_BLOOM)) {
                continue;
            }
            if (HotIronBloomItem.isExpired(stack, now)) {
                modifiable.setStackInSlot(slot, HotIronBloomItem.cooledCopy(stack));
            } else if (supportsHeat) {
                HotIronBloomItem.refresh(stack, now);
            } else {
                HotIronBloomItem.initializeIfMissing(stack, now);
            }
        }
    }

    @Unique
    private static IItemHandler iwcompat$itemHandler(BlockEntity machine) {
        try {
            Method method = iwcompat$getItemStackHandler;
            if (method == null) {
                method = machine.getClass().getMethod("getItemStackHandler");
                iwcompat$getItemStackHandler = method;
            }
            Object handler = method.invoke(machine);
            if (handler instanceof IItemHandler itemHandler) {
                return itemHandler;
            }
            throw new IllegalStateException("YTech primitive machine returned a non-item handler");
        } catch (NoSuchMethodException | IllegalAccessException | InvocationTargetException exception) {
            throw new IllegalStateException(
                    "YTech primitive machine inventory contract changed; "
                            + "hot-bloom cooling cannot be enforced safely",
                    exception
            );
        }
    }
}
