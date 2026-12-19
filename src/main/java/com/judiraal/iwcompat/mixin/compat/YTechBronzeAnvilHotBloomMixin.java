package com.judiraal.iwcompat.mixin.compat;

import com.judiraal.iwcompat.IWItems;
import com.judiraal.iwcompat.metallurgy.HotIronBloomItem;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(
        targets = "com.yanny.ytech.configuration.block_entity.BronzeAnvilBlockEntity",
        remap = false
)
public abstract class YTechBronzeAnvilHotBloomMixin {
    @Shadow
    public abstract ItemStack getItem();

    @Inject(method = "onUse", at = @At("HEAD"), cancellable = true, require = 1)
    private void iwcompat$rejectCooledBloom(
            net.minecraft.world.level.block.state.BlockState state,
            Level level,
            net.minecraft.core.BlockPos pos,
            Player player,
            InteractionHand hand,
            net.minecraft.world.phys.BlockHitResult hit,
            CallbackInfoReturnable<ItemInteractionResult> callback
    ) {
        if (level.isClientSide) {
            return;
        }
        ItemStack placed = getItem();
        ItemStack held = player.getItemInHand(hand);
        long now = level.getGameTime();
        if (placed.is(IWItems.HOT_IRON_BLOOM)) {
            HotIronBloomItem.initializeIfMissing(placed, now);
        }
        if (held.is(IWItems.HOT_IRON_BLOOM)) {
            HotIronBloomItem.initializeIfMissing(held, now);
        }
        boolean stalePlaced = placed.is(IWItems.HOT_IRON_BLOOM)
                && HotIronBloomItem.isExpired(placed, now)
                && !held.isEmpty();
        boolean staleHeld = held.is(IWItems.HOT_IRON_BLOOM)
                && HotIronBloomItem.isExpired(held, now);
        if (stalePlaced || staleHeld) {
            player.displayClientMessage(
                    Component.translatable("message.immersivewilderness.hot_iron_bloom.cooled"),
                    true
            );
            callback.setReturnValue(ItemInteractionResult.SUCCESS);
        }
    }
}
