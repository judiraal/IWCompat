package com.judiraal.iwcompat.retort;

import com.judiraal.iwcompat.IWBlocks;
import com.judiraal.iwcompat.IWRecipes;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

public final class RetortingRecipe implements Recipe<RetortingRecipeInput> {
    private final Ingredient charge;
    private final int chargeCount;
    private final Ingredient reductant;
    private final int reductantCount;
    private final Ingredient retort;
    private final ItemStack result;
    private final int duration;
    private final int minTemperature;

    public RetortingRecipe(
            Ingredient charge,
            int chargeCount,
            Ingredient reductant,
            int reductantCount,
            Ingredient retort,
            ItemStack result,
            int duration,
            int minTemperature
    ) {
        this.charge = charge;
        this.chargeCount = chargeCount;
        this.reductant = reductant;
        this.reductantCount = reductantCount;
        this.retort = retort;
        this.result = result;
        this.duration = duration;
        this.minTemperature = minTemperature;
    }

    @Override
    public boolean matches(RetortingRecipeInput input, Level level) {
        return charge.test(input.charge())
                && input.charge().getCount() >= chargeCount
                && reductant.test(input.reductant())
                && input.reductant().getCount() >= reductantCount
                && retort.test(input.retort());
    }

    @Override
    public ItemStack assemble(RetortingRecipeInput input, HolderLookup.Provider registries) {
        return result.copy();
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    @Override
    public ItemStack getResultItem(HolderLookup.Provider registries) {
        return result;
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        NonNullList<Ingredient> ingredients = NonNullList.create();
        ingredients.add(charge);
        ingredients.add(reductant);
        ingredients.add(retort);
        return ingredients;
    }

    @Override
    public ItemStack getToastSymbol() {
        return new ItemStack(IWBlocks.RETORT_BANK.get());
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return IWRecipes.RETORTING_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return IWRecipes.RETORTING_TYPE.get();
    }

    public Ingredient charge() {
        return charge;
    }

    public int chargeCount() {
        return chargeCount;
    }

    public Ingredient reductant() {
        return reductant;
    }

    public int reductantCount() {
        return reductantCount;
    }

    public Ingredient retort() {
        return retort;
    }

    public ItemStack result() {
        return result;
    }

    public int duration() {
        return duration;
    }

    public int minTemperature() {
        return minTemperature;
    }

    public boolean accepts(ItemStack stack) {
        return charge.test(stack) || reductant.test(stack) || retort.test(stack);
    }

    public boolean matchesCharge(ItemStack first, ItemStack second) {
        return matchesOrderedCharge(first, second) || matchesOrderedCharge(second, first);
    }

    private boolean matchesOrderedCharge(ItemStack chargeStack, ItemStack reductantStack) {
        return charge.test(chargeStack)
                && chargeStack.getCount() >= chargeCount
                && reductant.test(reductantStack)
                && reductantStack.getCount() >= reductantCount;
    }

    public static final class Serializer implements RecipeSerializer<RetortingRecipe> {
        private static final MapCodec<RetortingRecipe> CODEC =
                RecordCodecBuilder.mapCodec(instance ->
                        instance.group(
                                        Ingredient.CODEC_NONEMPTY.fieldOf("charge")
                                                .forGetter(RetortingRecipe::charge),
                                        Codec.intRange(1, 64).fieldOf("charge_count")
                                                .forGetter(RetortingRecipe::chargeCount),
                                        Ingredient.CODEC_NONEMPTY.fieldOf("reductant")
                                                .forGetter(RetortingRecipe::reductant),
                                        Codec.intRange(1, 64).fieldOf("reductant_count")
                                                .forGetter(RetortingRecipe::reductantCount),
                                        Ingredient.CODEC_NONEMPTY.fieldOf("retort")
                                                .forGetter(RetortingRecipe::retort),
                                        ItemStack.STRICT_CODEC.fieldOf("result")
                                                .forGetter(RetortingRecipe::result),
                                        Codec.intRange(20, 72_000).fieldOf("duration")
                                                .forGetter(RetortingRecipe::duration),
                                        Codec.intRange(20, 2_000).fieldOf("min_temperature")
                                                .forGetter(RetortingRecipe::minTemperature)
                                )
                                .apply(instance, RetortingRecipe::new)
                );
        private static final StreamCodec<RegistryFriendlyByteBuf, RetortingRecipe> STREAM_CODEC =
                StreamCodec.of(Serializer::toNetwork, Serializer::fromNetwork);

        @Override
        public MapCodec<RetortingRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, RetortingRecipe> streamCodec() {
            return STREAM_CODEC;
        }

        private static RetortingRecipe fromNetwork(RegistryFriendlyByteBuf buffer) {
            return new RetortingRecipe(
                    Ingredient.CONTENTS_STREAM_CODEC.decode(buffer),
                    buffer.readVarInt(),
                    Ingredient.CONTENTS_STREAM_CODEC.decode(buffer),
                    buffer.readVarInt(),
                    Ingredient.CONTENTS_STREAM_CODEC.decode(buffer),
                    ItemStack.STREAM_CODEC.decode(buffer),
                    buffer.readVarInt(),
                    buffer.readVarInt()
            );
        }

        private static void toNetwork(RegistryFriendlyByteBuf buffer, RetortingRecipe recipe) {
            Ingredient.CONTENTS_STREAM_CODEC.encode(buffer, recipe.charge);
            buffer.writeVarInt(recipe.chargeCount);
            Ingredient.CONTENTS_STREAM_CODEC.encode(buffer, recipe.reductant);
            buffer.writeVarInt(recipe.reductantCount);
            Ingredient.CONTENTS_STREAM_CODEC.encode(buffer, recipe.retort);
            ItemStack.STREAM_CODEC.encode(buffer, recipe.result);
            buffer.writeVarInt(recipe.duration);
            buffer.writeVarInt(recipe.minTemperature);
        }
    }
}
