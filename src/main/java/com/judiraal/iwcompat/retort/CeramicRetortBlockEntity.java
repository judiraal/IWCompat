package com.judiraal.iwcompat.retort;

import com.judiraal.iwcompat.IWBlockEntities;
import com.judiraal.iwcompat.IWItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;

public final class CeramicRetortBlockEntity extends BlockEntity {
    private static final int MAX_DAMAGE = 8;
    private int damage;
    private boolean installed = true;

    public CeramicRetortBlockEntity(BlockPos pos, BlockState state) {
        super(IWBlockEntities.CERAMIC_RETORT.get(), pos, state);
    }

    public void setDamage(int damage) {
        this.damage = Math.clamp(damage, 0, MAX_DAMAGE - 1);
        installed = true;
        syncWearState();
    }

    public ItemStack retortStack() {
        if (!installed) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = new ItemStack(IWItems.CERAMIC_RETORT.get());
        stack.setDamageValue(damage);
        return stack;
    }

    public ItemStack takeRetort() {
        ItemStack stack = retortStack();
        installed = false;
        setChanged();
        return stack;
    }

    void discardRetort() {
        installed = false;
        setChanged();
    }

    public void consumeUse() {
        if (level == null || level.isClientSide || !installed) {
            return;
        }

        int nextDamage = damage + 1;
        if (nextDamage >= MAX_DAMAGE) {
            installed = false;
            setChanged();
            level.playSound(
                    null,
                    worldPosition,
                    SoundEvents.DECORATED_POT_SHATTER,
                    SoundSource.BLOCKS,
                    0.8F,
                    0.75F
            );
            level.gameEvent(GameEvent.BLOCK_DESTROY, worldPosition, GameEvent.Context.of(getBlockState()));
            level.removeBlock(worldPosition, false);
            return;
        }

        damage = nextDamage;
        syncWearState();
        level.playSound(
                null,
                worldPosition,
                SoundEvents.DECORATED_POT_HIT,
                SoundSource.BLOCKS,
                0.5F,
                damage >= 6 ? 0.7F : 0.9F
        );
        level.gameEvent(GameEvent.BLOCK_CHANGE, worldPosition, GameEvent.Context.of(getBlockState()));
    }

    private void syncWearState() {
        setChanged();
        if (level == null) {
            return;
        }
        BlockState state = getBlockState();
        int wear = CeramicRetortBlock.wearForDamage(damage);
        if (state.hasProperty(CeramicRetortBlock.WEAR) && state.getValue(CeramicRetortBlock.WEAR) != wear) {
            level.setBlock(worldPosition, state.setValue(CeramicRetortBlock.WEAR, wear), Block.UPDATE_ALL);
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        damage = Math.clamp(tag.getInt("damage"), 0, MAX_DAMAGE - 1);
        installed = !tag.contains("installed") || tag.getBoolean("installed");
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("damage", damage);
        tag.putBoolean("installed", installed);
    }
}
