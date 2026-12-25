// Modified for Industrial Nexus (2026-12): changed for Minecraft 1.21.4.
package com.refinedmods.refinedstorage.fabric.support;

import com.refinedmods.refinedstorage.common.support.RecipeProvider;

import java.util.stream.Stream;

import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeMap;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

public class SynchronizedRecipesRecipeProvider implements RecipeProvider {
    private final RecipeMap synchronizedRecipes;

    public SynchronizedRecipesRecipeProvider(final RecipeMap synchronizedRecipes) {
        this.synchronizedRecipes = synchronizedRecipes;
    }

    @Override
    public <I extends RecipeInput, T extends Recipe<I>> Stream<RecipeHolder<T>> getRecipesFor(final RecipeType<T> type,
                                                                                              final I container,
                                                                                              final Level level) {
        return synchronizedRecipes.getRecipesFor(type, container, level);
    }
}
