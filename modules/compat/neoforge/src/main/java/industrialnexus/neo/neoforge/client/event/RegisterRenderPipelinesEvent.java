/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

// Copied from NeoForge 26.1.2.126 for Industrial Nexus (2026-12); the package was renamed so that it cannot clash with NeoForge.
package industrialnexus.neo.neoforge.client.event;

import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import java.util.function.Consumer;
import industrialnexus.neo.bus.api.Event;
import industrialnexus.neo.bus.api.ICancellableEvent;
import industrialnexus.neo.fml.event.IModBusEvent;
import org.jetbrains.annotations.ApiStatus;

/**
 * Fired to allow mods to register custom {@linkplain RenderPipeline pipelines}.
 * This event is fired after the default Minecraft pipelines have been registered.
 *
 * <p>This event is not {@linkplain ICancellableEvent cancellable}.</p>
 *
 * <p>This event is fired on the mod-specific event bus, only on the {@linkplain LogicalSide#CLIENT logical client}.</p>
 */
public class RegisterRenderPipelinesEvent extends Event implements IModBusEvent {
    private final Consumer<RenderPipeline> registrar;

    @ApiStatus.Internal
    public RegisterRenderPipelinesEvent(Consumer<RenderPipeline> registrar) {
        this.registrar = registrar;
    }

    /**
     * Registers a {@link RenderPipeline}
     *
     * @param pipeline a pipeline
     */
    public void registerPipeline(RenderPipeline pipeline) {
        registrar.accept(pipeline);
    }
}
