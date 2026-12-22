/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

// Copied from NeoForge 26.4.1.5-beta for Industrial Nexus (2026-12); the package was renamed so that it cannot clash with NeoForge.
package industrialnexus.neo.neoforge.client.event;

import java.util.Locale;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.resources.model.sprite.MaterialBaker;
import net.minecraft.world.level.material.Fluid;
import industrialnexus.neo.bus.api.Event;
import industrialnexus.neo.fml.event.IModBusEvent;
import org.jetbrains.annotations.ApiStatus;

/// Event fired when [FluidModel.Unbaked]s are created.
///
/// This event is fired on a worker thread during model loading. It is used to register custom fluid models.
///
/// This event is fired on the mod-specific event bus, only on the [logical client][LogicalSide#CLIENT]
public final class RegisterFluidModelsEvent extends Event implements IModBusEvent {
    private final Map<Fluid, FluidModel> models;
    private final MaterialBaker materials;

    @ApiStatus.Internal
    public RegisterFluidModelsEvent(Map<Fluid, FluidModel> models, MaterialBaker materials) {
        this.models = models;
        this.materials = materials;
    }

    /// Register the given [FluidModel.Unbaked] for the given [Fluid]
    public void register(Supplier<? extends Fluid> fluid, FluidModel.Unbaked model) {
        this.register(fluid.get(), model);
    }

    /// Register the given [FluidModel.Unbaked] for the given [Fluid]
    public void register(Fluid fluid, FluidModel.Unbaked model) {
        FluidModel baked = model.bake(materials, fluid::toString);
        FluidModel prevModel = this.models.putIfAbsent(fluid, baked);
        if (prevModel != null) {
            throw new IllegalStateException(String.format(
                    Locale.ROOT,
                    "Duplicate FluidModel registration for Fluid %s (old: %s, new: %s)",
                    fluid,
                    prevModel,
                    model));
        }
    }
}
