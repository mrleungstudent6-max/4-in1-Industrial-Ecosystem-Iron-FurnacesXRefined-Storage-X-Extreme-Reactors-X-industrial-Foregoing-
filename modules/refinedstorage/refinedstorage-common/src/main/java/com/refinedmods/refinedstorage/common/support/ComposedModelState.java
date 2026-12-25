// Modified for Industrial Nexus (2026-12): changed for Minecraft 1.21.11.
package com.refinedmods.refinedstorage.common.support;

import com.mojang.math.Transformation;
import net.minecraft.client.resources.model.ModelState;

public final class ComposedModelState implements ModelState {
    private final ModelState parent;
    private final Transformation transformation;

    public ComposedModelState(final ModelState parent, final Transformation transformation) {
        this.parent = parent;
        this.transformation = parent.getRotation().compose(transformation);
    }

    @Override
    public Transformation getRotation() {
        return transformation;
    }

    @Override
    public boolean isUvLocked() {
        return parent.isUvLocked();
    }
}
