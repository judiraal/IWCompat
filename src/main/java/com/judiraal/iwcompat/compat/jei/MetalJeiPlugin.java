package com.judiraal.iwcompat.compat.jei;

import com.judiraal.iwcompat.IWBlocks;
import com.judiraal.iwcompat.IWRecipes;
import com.judiraal.iwcompat.retort.RetortingRecipe;
import java.util.List;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.RecipeHolder;

@JeiPlugin
public final class MetalJeiPlugin implements IModPlugin {
    private static final ResourceLocation PLUGIN_ID =
            ResourceLocation.fromNamespaceAndPath("immersivewilderness", "workshop_metals");

    @Override
    public ResourceLocation getPluginUid() {
        return PLUGIN_ID;
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        registration.addRecipeCategories(
                new RetortingRecipeCategory(registration.getJeiHelpers().getGuiHelper())
        );
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        if (Minecraft.getInstance().level == null) {
            return;
        }

        List<RecipeHolder<RetortingRecipe>> retortingRecipes = Minecraft.getInstance()
                .level
                .getRecipeManager()
                .getAllRecipesFor(IWRecipes.RETORTING_TYPE.get());
        registration.addRecipes(RetortingRecipeCategory.RECIPE_TYPE, retortingRecipes);
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalyst(
                IWBlocks.RETORT_BANK.get(),
                RetortingRecipeCategory.RECIPE_TYPE
        );
        registration.addRecipeCatalyst(
                IWBlocks.CERAMIC_RETORT.get(),
                RetortingRecipeCategory.RECIPE_TYPE
        );
        Item alloySmelter = BuiltInRegistries.ITEM.get(
                ResourceLocation.fromNamespaceAndPath("ytech", "primitive_alloy_smelter")
        );
        if (alloySmelter != net.minecraft.world.item.Items.AIR) {
            registration.addRecipeCatalyst(
                    alloySmelter,
                    RetortingRecipeCategory.RECIPE_TYPE
            );
        }
    }
}
