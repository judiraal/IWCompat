package com.judiraal.iwcompat;

import com.judiraal.iwcompat.retort.CeramicRetortBlock;
import com.judiraal.iwcompat.retort.RetortBankBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class IWBlocks {
    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks("immersivewilderness");
    /*
     * Registry ids retain their original zinc-prefixed names so existing worlds and
     * inventories keep loading while the apparatus itself becomes recipe-agnostic.
     */
    public static final DeferredBlock<CeramicRetortBlock> CERAMIC_RETORT = BLOCKS.registerBlock(
            "zinc_retort",
            CeramicRetortBlock::new,
            BlockBehaviour.Properties.ofFullCopy(Blocks.TERRACOTTA)
                    .strength(1.5F, 3.0F)
                    .noOcclusion()
                    .pushReaction(PushReaction.BLOCK)
    );
    public static final DeferredBlock<RetortBankBlock> RETORT_BANK = BLOCKS.registerBlock(
            "zinc_retort_bank",
            RetortBankBlock::new,
            BlockBehaviour.Properties.ofFullCopy(Blocks.BRICKS)
                    .strength(3.0F, 6.0F)
                    .lightLevel(state -> state.getValue(RetortBankBlock.LIT) ? 6 : 0)
                    .pushReaction(PushReaction.BLOCK)
    );

    private IWBlocks() {
    }

    public static void register(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
    }
}
