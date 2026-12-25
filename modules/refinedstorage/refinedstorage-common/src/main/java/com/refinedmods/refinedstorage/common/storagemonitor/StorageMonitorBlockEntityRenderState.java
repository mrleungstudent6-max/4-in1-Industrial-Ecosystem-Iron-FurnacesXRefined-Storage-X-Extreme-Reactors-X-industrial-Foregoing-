// Modified for Industrial Nexus (2026-12): changed for Minecraft 1.21.4.
package com.refinedmods.refinedstorage.common.storagemonitor;

import com.refinedmods.refinedstorage.api.resource.ResourceKey;
import com.refinedmods.refinedstorage.common.support.direction.OrientedDirection;

import com.refinedmods.refinedstorage.common.past.BlockEntityRenderState;
import org.jspecify.annotations.Nullable;

public class StorageMonitorBlockEntityRenderState extends BlockEntityRenderState {
    public boolean active;
    @Nullable
    public OrientedDirection direction;
    @Nullable
    public ResourceKey configuredResource;
    public long amount;
    public long seed;
}
