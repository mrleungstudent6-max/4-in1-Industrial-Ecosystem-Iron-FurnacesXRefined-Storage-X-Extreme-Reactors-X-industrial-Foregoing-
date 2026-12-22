/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

// Copied from NeoForge 26.4.1.5-beta for Industrial Nexus (2026-12); the package was renamed so that it cannot clash with NeoForge.
package industrialnexus.neo.neoforge.client.event;

import com.google.common.collect.ImmutableList;
import java.util.List;
import net.minecraft.client.color.block.BlockColors;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ColorResolver;
import industrialnexus.neo.bus.api.Event;
import industrialnexus.neo.bus.api.ICancellableEvent;
import industrialnexus.neo.fml.LogicalSide;
import industrialnexus.neo.fml.event.IModBusEvent;
import org.jetbrains.annotations.ApiStatus;

/**
 * Fired for registering block and item color handlers at the appropriate time.
 * See the two subclasses for registering block or item color handlers.
 *
 * <p>These events are fired on the mod-specific event bus, only on the {@linkplain LogicalSide#CLIENT logical client}.</p>
 *
 * @see BlockTintSources
 * @see RegisterColorHandlersEvent.ColorResolvers
 */
public abstract class RegisterColorHandlersEvent extends Event implements IModBusEvent {
    @ApiStatus.Internal
    protected RegisterColorHandlersEvent() {}

    /**
     * Fired for registering block color handlers.
     *
     * <p>This event is not {@linkplain ICancellableEvent cancellable}.</p>
     *
     * <p>This event is fired on the mod-specific event bus, only on the {@linkplain LogicalSide#CLIENT logical client}.</p>
     */
    public static class BlockTintSources extends RegisterColorHandlersEvent {
        private final BlockColors blockColors;

        @ApiStatus.Internal
        public BlockTintSources(BlockColors blockColors) {
            this.blockColors = blockColors;
        }

        /**
         * {@return the block colors registry}
         *
         * @see BlockColors#register(List, net.minecraft.world.level.block.Block...)
         */
        public BlockColors getBlockColors() {
            return blockColors;
        }

        /**
         * Registers a list of {@link BlockTintSource}s for a set of blocks.
         *
         * @param tintSources The color provider
         * @param blocks      The blocks
         */
        public void register(List<BlockTintSource> tintSources, net.minecraft.world.level.block.Block... blocks) {
            blockColors.register(tintSources, blocks);
        }
    }
}
