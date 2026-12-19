package com.judiraal.iwcompat;

import com.judiraal.iwcompat.retort.CeramicRetortBlockEntity;
import com.judiraal.iwcompat.retort.RetortBankBlockEntity;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class IWBlockEntities {
    private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_TYPES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, "immersivewilderness");
    public static final Supplier<BlockEntityType<RetortBankBlockEntity>> RETORT_BANK =
            BLOCK_ENTITY_TYPES.register(
                    "zinc_retort_bank",
                    () -> BlockEntityType.Builder.of(
                                    RetortBankBlockEntity::new,
                                    IWBlocks.RETORT_BANK.get()
                            )
                            .build(null)
            );
    public static final Supplier<BlockEntityType<CeramicRetortBlockEntity>> CERAMIC_RETORT =
            BLOCK_ENTITY_TYPES.register(
                    "zinc_retort",
                    () -> BlockEntityType.Builder.of(
                                    CeramicRetortBlockEntity::new,
                                    IWBlocks.CERAMIC_RETORT.get()
                            )
                            .build(null)
            );

    private IWBlockEntities() {
    }

    public static void register(IEventBus modEventBus) {
        BLOCK_ENTITY_TYPES.register(modEventBus);
    }
}
