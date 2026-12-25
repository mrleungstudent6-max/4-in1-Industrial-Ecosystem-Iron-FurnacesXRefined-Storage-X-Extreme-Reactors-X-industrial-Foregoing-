// Modified for Industrial Nexus (2026-12): ported to Minecraft 1.21.10.
package com.refinedmods.refinedstorage.common.support.containermenu;

import java.util.function.Function;

import net.minecraft.resources.ResourceLocation;

public record PropertyType<T>(ResourceLocation id,
                              Function<T, Integer> serializer,
                              Function<Integer, T> deserializer) {
}
