// Modified for Industrial Nexus (2026-12): changed for Minecraft 1.21.5.
package com.refinedmods.refinedstorage.common.storage.portablegrid;

import com.refinedmods.refinedstorage.common.storage.Disk;
import com.refinedmods.refinedstorage.common.support.direction.OrientedDirection;

import com.refinedmods.refinedstorage.common.past.BlockEntityRenderState;
import org.jspecify.annotations.Nullable;

public class DiskLedRenderState extends BlockEntityRenderState {
    @Nullable
    public Disk disk;
    @Nullable
    public OrientedDirection direction;
}
