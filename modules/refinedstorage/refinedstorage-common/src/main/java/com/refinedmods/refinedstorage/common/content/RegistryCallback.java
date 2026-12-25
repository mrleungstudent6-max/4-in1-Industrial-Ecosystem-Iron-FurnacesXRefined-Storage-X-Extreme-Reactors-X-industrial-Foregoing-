// Modified for Industrial Nexus (2026-12): ported to Minecraft 1.21.10.
package com.refinedmods.refinedstorage.common.content;

import java.util.function.Supplier;

import net.minecraft.resources.ResourceLocation;

@FunctionalInterface
public interface RegistryCallback<T> {
    <R extends T> Supplier<R> register(ResourceLocation id, Supplier<R> value);
}
