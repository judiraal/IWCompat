package com.judiraal.iwcompat.mixin.compat;

import com.judiraal.iwcompat.retort.CeramicRetortBlockEntity;
import com.judiraal.iwcompat.retort.RetortAssembly;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import javax.annotation.Nullable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.items.IItemHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Adds one physical prerequisite to YTech alloying without replacing its furnace
 * lifecycle: registered retorting charges may start and finish only beside one
 * complete retort assembly. A complete assembly may light and heat even if its
 * chimney stack cannot reach the recipe temperature. YTech continues to own its
 * GUI, fuel, temperature, progress, input consumption, and output insertion.
 */
@Pseudo
@Mixin(
        targets = "com.yanny.ytech.configuration.block_entity.PrimitiveAlloySmelterBlockEntity",
        remap = false
)
public abstract class YTechPrimitiveAlloySmelterMixin {
    @Unique
    private static volatile Method iwcompat$getItemStackHandler;

    @Shadow
    @Nullable
    private ItemStack recipeInputLeft;

    @Shadow
    @Nullable
    private ItemStack recipeInputRight;

    @Unique
    @Nullable
    private net.minecraft.core.BlockPos iwcompat$finishingRetortPos;

    @Unique
    private ItemStack iwcompat$expectedRetortOutput = ItemStack.EMPTY;

    @Unique
    private int iwcompat$outputCountBeforeFinish = -1;

    @Inject(
            method = "isValidRecipeInInput",
            at = @At("RETURN"),
            cancellable = true,
            require = 1
    )
    private void iwcompat$requireRetortAssembly(
            CallbackInfoReturnable<Boolean> callback
    ) {
        if (!callback.getReturnValue()) {
            return;
        }
        BlockEntity machine = (BlockEntity) (Object) this;
        if (machine.getLevel() == null) {
            return;
        }
        IItemHandler items = iwcompat$itemHandler(machine);
        ItemStack first = items.getStackInSlot(0);
        ItemStack second = items.getStackInSlot(1);
        if (!RetortAssembly.isRetortingCharge(machine.getLevel(), first, second)) {
            return;
        }
        callback.setReturnValue(
                RetortAssembly.findInstalled(
                        machine.getLevel(),
                        machine.getBlockPos(),
                        first,
                        second
                ).isPresent()
        );
    }

    /*
     * YTech attempts to start a recipe whenever both input slots are occupied,
     * including while previously loaded fuel is still burning. Its
     * isValidRecipeInInput hook only controls whether fresh fuel may be lit, so
     * the physical assembly must also be checked at the actual recipe-start
     * boundary.
     */
    @Inject(
            method = "startRecipe",
            at = @At("HEAD"),
            cancellable = true,
            require = 1
    )
    private void iwcompat$requireRetortAssemblyAtStart(CallbackInfo callback) {
        BlockEntity machine = (BlockEntity) (Object) this;
        if (machine.getLevel() == null) {
            return;
        }
        IItemHandler items = iwcompat$itemHandler(machine);
        ItemStack first = items.getStackInSlot(0);
        ItemStack second = items.getStackInSlot(1);
        if (RetortAssembly.isRetortingCharge(machine.getLevel(), first, second)
                && RetortAssembly.findInstalled(
                        machine.getLevel(),
                        machine.getBlockPos(),
                        first,
                        second
                ).isEmpty()) {
            callback.cancel();
        }
    }

    @Inject(
            method = "finishRecipe",
            at = @At("HEAD"),
            cancellable = true,
            require = 1
    )
    private void iwcompat$validateRetortBeforeOutput(CallbackInfo callback) {
        iwcompat$clearFinishProof();
        if (recipeInputLeft == null || recipeInputRight == null) {
            return;
        }
        BlockEntity machine = (BlockEntity) (Object) this;
        if (machine.getLevel() == null
                || !RetortAssembly.isRetortingCharge(
                        machine.getLevel(),
                        recipeInputLeft,
                        recipeInputRight
                )) {
            return;
        }
        RetortAssembly.Assembly assembly = RetortAssembly.findInstalled(
                machine.getLevel(),
                machine.getBlockPos(),
                recipeInputLeft,
                recipeInputRight
        ).orElse(null);
        if (assembly == null) {
            callback.cancel();
            return;
        }
        iwcompat$finishingRetortPos = assembly.retortPos();
        iwcompat$expectedRetortOutput = assembly.recipe().result().copy();
        ItemStack outputBefore = iwcompat$itemHandler(machine).getStackInSlot(3);
        iwcompat$outputCountBeforeFinish = outputBefore.isEmpty()
                ? 0
                : ItemStack.isSameItemSameComponents(outputBefore, iwcompat$expectedRetortOutput)
                        ? outputBefore.getCount()
                        : -1;
    }

    @Inject(
            method = "finishRecipe",
            at = @At("TAIL"),
            require = 1
    )
    private void iwcompat$wearRetortAfterOutput(CallbackInfo callback) {
        BlockEntity machine = (BlockEntity) (Object) this;
        if (iwcompat$finishingRetortPos == null
                || iwcompat$expectedRetortOutput.isEmpty()
                || iwcompat$outputCountBeforeFinish < 0
                || machine.getLevel() == null) {
            iwcompat$clearFinishProof();
            return;
        }
        ItemStack outputAfter = iwcompat$itemHandler(machine).getStackInSlot(3);
        boolean producedExpectedOutput =
                ItemStack.isSameItemSameComponents(outputAfter, iwcompat$expectedRetortOutput)
                        && outputAfter.getCount()
                                >= iwcompat$outputCountBeforeFinish
                                        + iwcompat$expectedRetortOutput.getCount();
        if (producedExpectedOutput
                && machine.getLevel().getBlockEntity(iwcompat$finishingRetortPos)
                instanceof CeramicRetortBlockEntity retort) {
            retort.consumeUse();
        }
        iwcompat$clearFinishProof();
    }

    @Unique
    private void iwcompat$clearFinishProof() {
        iwcompat$finishingRetortPos = null;
        iwcompat$expectedRetortOutput = ItemStack.EMPTY;
        iwcompat$outputCountBeforeFinish = -1;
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
            throw new IllegalStateException(
                    "YTech primitive alloy smelter returned a non-item handler: "
                            + (handler == null ? "null" : handler.getClass().getName())
            );
        } catch (NoSuchMethodException | IllegalAccessException | InvocationTargetException exception) {
            throw new IllegalStateException(
                    "YTech primitive alloy smelter inventory contract changed; "
                            + "retorting is disabled to prevent a phase bypass",
                    exception
            );
        }
    }
}
