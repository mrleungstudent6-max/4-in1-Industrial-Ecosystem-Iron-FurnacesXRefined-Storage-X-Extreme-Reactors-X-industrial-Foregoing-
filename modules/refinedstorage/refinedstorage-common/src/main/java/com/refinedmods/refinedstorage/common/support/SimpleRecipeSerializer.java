package com.refinedmods.refinedstorage.common.support;

import com.mojang.serialization.MapCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;

// Added for Industrial Nexus (2026-12): on Minecraft 1.21.11 a recipe serializer is an interface.
public record SimpleRecipeSerializer<T extends Recipe<?>>(
    MapCodec<T> codec,
    StreamCodec<RegistryFriendlyByteBuf, T> streamCodec
) implements RecipeSerializer<T> {
}
