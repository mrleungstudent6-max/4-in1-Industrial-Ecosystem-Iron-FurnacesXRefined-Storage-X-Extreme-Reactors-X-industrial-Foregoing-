/*
 * This file is part of Titanium
 * Copyright (C) 2026, Horizon Studio <contact@hrznstudio.com>.
 *
 * This code is licensed under GNU Lesser General Public License v3.0, the full license text can be found in LICENSE.txt
 */

// Modified for Industrial Nexus (2026-12): changed for Minecraft 1.21.11.
package com.hrznstudio.titanium.fluid;

import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.material.FluidState;
import net.neoforged.neoforge.fluids.FluidStack;
import org.jspecify.annotations.Nullable;

public class ClientFluidTypeExtensions implements TitaniumFluidRenderProperties {

    private final ResourceLocation still;
    private final ResourceLocation flow;
    private final @Nullable ResourceLocation overlay;

    public ClientFluidTypeExtensions(ResourceLocation still, ResourceLocation flow) {
        this(still, flow, null);
    }

    public ClientFluidTypeExtensions(ResourceLocation still, ResourceLocation flow, @Nullable ResourceLocation overlay) {
        this.still = still;
        this.flow = flow;
        this.overlay = overlay;
    }

    @Override
    public ResourceLocation getStillTexture() {
        return still;
    }

    @Override
    public ResourceLocation getFlowingTexture() {
        return flow;
    }

    @Override
    public @Nullable ResourceLocation getOverlayTexture() {
        return overlay;
    }

    /**
     * Legacy-compatible tint hook for subclasses that use one color everywhere.
     */
    @Override
    public int getTintColor() {
        return -1;
    }

    /**
     * Tint hook used for fluid item stacks.
     */
    @Override
    public int getTintColor(FluidStack stack) {
        return getTintColor();
    }

    /**
     * Tint hook used when the fluid is rendered in the world.
     */
    @Override
    public int getTintColor(FluidState fluidState, BlockAndTintGetter level, BlockPos pos) {
        return getTintColor(new FluidStack(fluidState.getType(), 1000));
    }

}
