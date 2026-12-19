package com.judiraal.iwcompat.retort;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeInput;

public record RetortingRecipeInput(
        ItemStack charge,
        ItemStack reductant,
        ItemStack retort
) implements RecipeInput {
    @Override
    public ItemStack getItem(int index) {
        return switch (index) {
            case 0 -> charge;
            case 1 -> reductant;
            case 2 -> retort;
            default -> throw new IllegalArgumentException("Retorting input has no slot " + index);
        };
    }

    @Override
    public int size() {
        return 3;
    }
}
