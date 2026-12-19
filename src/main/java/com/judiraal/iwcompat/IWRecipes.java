package com.judiraal.iwcompat;

import com.judiraal.iwcompat.retort.RetortingRecipe;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class IWRecipes {
    private static final ResourceLocation RETORTING_ID =
            ResourceLocation.fromNamespaceAndPath("immersivewilderness", "retorting");
    private static final DeferredRegister<RecipeType<?>> RECIPE_TYPES =
            DeferredRegister.create(Registries.RECIPE_TYPE, "immersivewilderness");
    private static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS =
            DeferredRegister.create(Registries.RECIPE_SERIALIZER, "immersivewilderness");
    public static final Supplier<RecipeType<RetortingRecipe>> RETORTING_TYPE =
            RECIPE_TYPES.register("retorting", () -> RecipeType.simple(RETORTING_ID));
    public static final Supplier<RecipeSerializer<RetortingRecipe>> RETORTING_SERIALIZER =
            RECIPE_SERIALIZERS.register("retorting", RetortingRecipe.Serializer::new);
    private IWRecipes() {
    }

    public static void register(IEventBus modEventBus) {
        RECIPE_TYPES.register(modEventBus);
        RECIPE_SERIALIZERS.register(modEventBus);
    }
}
