/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

// Copied from NeoForge 26.1.2.126 for Industrial Nexus (2026-12); the package was renamed so that it cannot clash with NeoForge.
package industrialnexus.neo.neoforge.client.event;

import com.google.common.collect.ImmutableList;
import com.mojang.serialization.MapCodec;
import java.util.List;
import net.minecraft.client.color.block.BlockColors;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ExtraCodecs;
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
 * @see RegisterColorHandlersEvent.ItemTintSources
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
        private final java.util.function.BiConsumer<List<BlockTintSource>, net.minecraft.world.level.block.Block[]> output;

        @ApiStatus.Internal
        public BlockTintSources(java.util.function.BiConsumer<List<BlockTintSource>, net.minecraft.world.level.block.Block[]> output) {
            this.output = output;
        }

        public void register(List<BlockTintSource> tintSources, net.minecraft.world.level.block.Block... blocks) {
            output.accept(tintSources, blocks);
        }
    }

    /**
     * Fired for registering item color handlers.
     * <p>
     * This event is fired on the mod-specific event bus, only on the {@linkplain LogicalSide#CLIENT logical client}
     *
     * @see ItemTintSource
     * @see ItemTintSources
     */
    public static class ItemTintSources extends RegisterColorHandlersEvent {
        private final ExtraCodecs.LateBoundIdMapper<Identifier, MapCodec<? extends ItemTintSource>> idMapper;

        @ApiStatus.Internal
        public ItemTintSources(ExtraCodecs.LateBoundIdMapper<Identifier, MapCodec<? extends ItemTintSource>> idMapper) {
            this.idMapper = idMapper;
        }

        public void register(Identifier location, MapCodec<? extends ItemTintSource> source) {
            this.idMapper.put(location, source);
        }
    }
}
