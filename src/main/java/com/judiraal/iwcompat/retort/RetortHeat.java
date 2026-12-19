package com.judiraal.iwcompat.retort;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Identifies the YTech heat source used by a retort assembly.
 *
 * <p>YTech itself remains authoritative for chimney detection, attainable and
 * current temperature, fuel consumption, and recipe progress.</p>
 */
final class RetortHeat {
    private static final ResourceLocation ALLOY_SMELTER =
            ResourceLocation.fromNamespaceAndPath("ytech", "primitive_alloy_smelter");

    private RetortHeat() {
    }

    static boolean isAlloySmelter(BlockState state) {
        ResourceLocation id = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        return ALLOY_SMELTER.equals(id);
    }
}
