// Modified for Industrial Nexus (2026-12): ported to Minecraft 1.21.10.
package com.refinedmods.refinedstorage.common.support;

import com.refinedmods.refinedstorage.common.content.BlockProperties;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;

public final class SimpleStoneBlock extends Block {
    public SimpleStoneBlock(final ResourceLocation id) {
        super(BlockProperties.stone(id));
    }
}
