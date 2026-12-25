// Modified for Industrial Nexus (2026-12): changed for Minecraft 1.21.8.
package com.refinedmods.refinedstorage.common.support.render;

import com.refinedmods.refinedstorage.common.storage.Disk;
import com.refinedmods.refinedstorage.common.support.direction.OrientedDirection;

import com.refinedmods.refinedstorage.common.past.BlockEntityRenderState;
import org.jspecify.annotations.Nullable;

public class DiskLedsRenderState extends BlockEntityRenderState {
    public Disk @Nullable [] disks;
    @Nullable
    public OrientedDirection direction;
}
