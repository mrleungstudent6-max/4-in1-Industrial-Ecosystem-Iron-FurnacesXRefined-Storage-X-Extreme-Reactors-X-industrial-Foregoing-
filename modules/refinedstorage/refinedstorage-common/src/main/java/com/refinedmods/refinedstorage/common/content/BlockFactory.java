// Modified for Industrial Nexus (2026-12): ported to Minecraft 1.21.10.
package com.refinedmods.refinedstorage.common.content;

import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;

@FunctionalInterface
public interface BlockFactory<T extends Block> {
    T createBlock(ResourceLocation id, DyeColor color, MutableComponent name);
}
