package com.judiraal.iwcompat.compat.jei;

import com.judiraal.iwcompat.IWBlocks;
import com.judiraal.iwcompat.retort.RetortingRecipe;
import java.util.Arrays;
import java.util.List;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.placement.HorizontalAlignment;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;

public final class RetortingRecipeCategory
        extends AbstractRecipeCategory<RecipeHolder<RetortingRecipe>> {
    private static final int WIDTH = 164;
    private static final int HEIGHT = 90;

    public static final RecipeType<RecipeHolder<RetortingRecipe>> RECIPE_TYPE =
            RecipeType.createRecipeHolderType(
                    ResourceLocation.fromNamespaceAndPath("immersivewilderness", "retorting")
            );

    public RetortingRecipeCategory(IGuiHelper guiHelper) {
        super(
                RECIPE_TYPE,
                Component.translatable("jei.immersivewilderness.retorting.title"),
                guiHelper.createDrawableItemLike(IWBlocks.RETORT_BANK.get()),
                WIDTH,
                HEIGHT
        );
    }

    @Override
    public void setRecipe(
            IRecipeLayoutBuilder builder,
            RecipeHolder<RetortingRecipe> holder,
            IFocusGroup focuses
    ) {
        RetortingRecipe recipe = holder.value();
        builder.addSlot(RecipeIngredientRole.INPUT, 0, 8)
                .setStandardSlotBackground()
                .addItemStacks(withCount(recipe.charge(), recipe.chargeCount()))
                .addRichTooltipCallback((slot, tooltip) -> tooltip.add(
                        Component.translatable("jei.immersivewilderness.retorting.charge")
                ));
        builder.addSlot(RecipeIngredientRole.INPUT, 26, 8)
                .setStandardSlotBackground()
                .addItemStacks(withCount(recipe.reductant(), recipe.reductantCount()))
                .addRichTooltipCallback((slot, tooltip) -> tooltip.add(
                        Component.translatable("jei.immersivewilderness.retorting.reductant")
                ));
        builder.addSlot(RecipeIngredientRole.INPUT, 52, 8)
                .setStandardSlotBackground()
                .addItemStack(new ItemStack(Items.CHARCOAL))
                .addRichTooltipCallback((slot, tooltip) -> tooltip.add(
                        Component.translatable("jei.immersivewilderness.retorting.fuel")
                ));
        builder.addSlot(RecipeIngredientRole.OUTPUT, 146, 8)
                .setOutputSlotBackground()
                .addItemStack(recipe.result().copy());

        ItemStack smelter = alloySmelterStack();
        if (!smelter.isEmpty()) {
            builder.addSlot(RecipeIngredientRole.CATALYST, 56, 66)
                    .setStandardSlotBackground()
                    .addItemStack(smelter)
                    .addRichTooltipCallback((slot, tooltip) -> tooltip.add(
                            Component.translatable("jei.immersivewilderness.retorting.smelter")
                    ));
        }
        builder.addSlot(RecipeIngredientRole.CATALYST, 82, 66)
                .setStandardSlotBackground()
                .addItemStack(new ItemStack(IWBlocks.RETORT_BANK.get()))
                .addRichTooltipCallback((slot, tooltip) -> tooltip.add(
                        Component.translatable("jei.immersivewilderness.retorting.bank")
                ));
        builder.addSlot(RecipeIngredientRole.CATALYST, 82, 42)
                .setStandardSlotBackground()
                .addItemStacks(withCount(recipe.retort(), 1))
                .addRichTooltipCallback((slot, tooltip) -> tooltip.add(
                        Component.translatable("jei.immersivewilderness.retorting.retort")
                ));
    }

    @Override
    public void createRecipeExtras(
            IRecipeExtrasBuilder builder,
            RecipeHolder<RetortingRecipe> holder,
            IFocusGroup focuses
    ) {
        RetortingRecipe recipe = holder.value();
        builder.addAnimatedRecipeArrow(recipe.duration()).setPosition(110, 8);
        builder.addText(
                        Component.translatable(
                                "jei.immersivewilderness.retorting.heat",
                                recipe.minTemperature()
                        ),
                        WIDTH,
                        12
                )
                .setPosition(0, 36)
                .setTextAlignment(HorizontalAlignment.CENTER);
        builder.addText(
                        Component.translatable("jei.immersivewilderness.retorting.assembly"),
                        48,
                        12
                )
                .setPosition(0, 69);
    }

    @Override
    public ResourceLocation getRegistryName(RecipeHolder<RetortingRecipe> holder) {
        return holder.id();
    }

    private static List<ItemStack> withCount(Ingredient ingredient, int count) {
        return Arrays.stream(ingredient.getItems())
                .map(stack -> stack.copyWithCount(count))
                .toList();
    }

    private static ItemStack alloySmelterStack() {
        Item item = BuiltInRegistries.ITEM.get(
                ResourceLocation.fromNamespaceAndPath("ytech", "primitive_alloy_smelter")
        );
        return item == Items.AIR ? ItemStack.EMPTY : new ItemStack(item);
    }
}
