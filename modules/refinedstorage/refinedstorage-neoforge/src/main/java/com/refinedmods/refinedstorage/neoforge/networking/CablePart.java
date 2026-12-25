// Modified for Industrial Nexus (2026-12): changed for Minecraft 1.21.11.
package com.refinedmods.refinedstorage.neoforge.networking;

import industrialnexus.models.BlockModelPart;
import industrialnexus.models.ModelBaker;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

public interface CablePart {
    ModelBaker.@Nullable SharedOperationKey<BlockModelPart> getKey(BlockState state);
}
