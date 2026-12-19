package com.judiraal.iwcompat.retort;

import com.judiraal.iwcompat.IWBlocks;
import com.judiraal.iwcompat.IWRecipes;
import com.judiraal.iwcompat.IWCompat;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;

/**
 * Server-authoritative description of the retorting structure around one
 * YTech primitive alloy smelter.
 */
public final class RetortAssembly {
    private RetortAssembly() {
    }

    public static boolean isRetortingCharge(Level level, ItemStack first, ItemStack second) {
        if (level == null) {
            return false;
        }
        for (RecipeHolder<RetortingRecipe> holder :
                level.getRecipeManager().getAllRecipesFor(IWRecipes.RETORTING_TYPE.get())) {
            if (holder.value().matchesCharge(first, second)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Finds one complete physical retort assembly for the charge.
     *
     * <p>Temperature is deliberately not checked here. YTech owns fuel, current
     * temperature, chimney-limited maximum temperature, and recipe progress. This
     * lets a valid retorting setup light and heat even when its chimney cannot
     * ultimately reach the recipe temperature, matching ordinary YTech alloying.</p>
     */
    public static Optional<Assembly> findInstalled(
            Level level,
            BlockPos smelterPos,
            ItemStack first,
            ItemStack second
    ) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return Optional.empty();
        }
        RetortingRecipe recipe = uniqueChargeRecipe(level, first, second);
        if (recipe == null) {
            return Optional.empty();
        }
        var permissions = serverLevel.getServer().getCommandStorage().get(IWCompat.PERMISSIONS);
        var resultId = BuiltInRegistries.ITEM.getKey(recipe.result().getItem());
        if (!permissions.getBoolean(resultId.toString())) return Optional.empty();
        if (!RetortHeat.isAlloySmelter(level.getBlockState(smelterPos))) {
            return Optional.empty();
        }

        Assembly found = null;
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            BlockPos bankPos = smelterPos.relative(direction);
            if (!level.getBlockState(bankPos).is(IWBlocks.RETORT_BANK)) {
                continue;
            }
            BlockPos retortPos = bankPos.above();
            if (!(level.getBlockEntity(retortPos) instanceof CeramicRetortBlockEntity retort)
                    || !recipe.retort().test(retort.retortStack())) {
                continue;
            }
            if (found != null) {
                return Optional.empty();
            }
            found = new Assembly(bankPos.immutable(), retortPos.immutable(), retort, recipe);
        }
        return Optional.ofNullable(found);
    }

    @Nullable
    private static RetortingRecipe uniqueChargeRecipe(
            Level level,
            ItemStack first,
            ItemStack second
    ) {
        RetortingRecipe found = null;
        for (RecipeHolder<RetortingRecipe> holder :
                level.getRecipeManager().getAllRecipesFor(IWRecipes.RETORTING_TYPE.get())) {
            RetortingRecipe candidate = holder.value();
            if (!candidate.matchesCharge(first, second)) {
                continue;
            }
            if (found != null) {
                return null;
            }
            found = candidate;
        }
        return found;
    }

    public record Assembly(
            BlockPos bankPos,
            BlockPos retortPos,
            CeramicRetortBlockEntity retort,
            RetortingRecipe recipe
    ) {
    }
}
