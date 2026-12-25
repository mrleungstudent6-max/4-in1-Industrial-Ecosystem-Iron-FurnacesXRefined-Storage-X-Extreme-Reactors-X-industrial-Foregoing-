// Modified for Industrial Nexus (2026-12): changed for Minecraft 1.21.11.
package com.refinedmods.refinedstorage.fabric.networking;

import com.refinedmods.refinedstorage.common.networking.CableConnections;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

import net.fabricmc.fabric.api.renderer.v1.mesh.QuadEmitter;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.client.resources.model.BlockModelRotation;
import net.minecraft.client.renderer.block.model.BlockStateModel;
import net.minecraft.client.renderer.block.model.BlockModelPart;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.renderer.block.model.SimpleModelWrapper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

import static com.refinedmods.refinedstorage.common.util.IdentifierUtil.createIdentifier;

class CableBlockStateModel implements BlockStateModel {
    private final TextureAtlasSprite particleMaterial;
    private final ModelBaker modelBaker;
    private final DyeColor color;
    @Nullable
    private final CablePart part;

    CableBlockStateModel(final TextureAtlasSprite particleMaterial, final ModelBaker modelBaker,
                         final DyeColor color, @Nullable final CablePart part) {
        this.particleMaterial = particleMaterial;
        this.modelBaker = modelBaker;
        this.color = color;
        this.part = part;
    }

    @Override
    public void emitQuads(final QuadEmitter emitter, final BlockAndTintGetter level, final BlockPos pos,
                          final BlockState state,
                          final RandomSource random, final Predicate<@Nullable Direction> cullTest) {
        if (!(level.getBlockEntityRenderData(pos) instanceof CableConnections connections)) {
            collectCorePart(emitter, cullTest);
            return;
        }
        modelBaker.compute(new SharedOperationKey(color, connections))
            .forEach(p -> p.emitQuads(emitter, cullTest));
        if (part != null) {
            final ModelBaker.SharedOperationKey<BlockModelPart> partKey = part.getKey(state);
            if (partKey != null) {
                modelBaker.compute(partKey).emitQuads(emitter, cullTest);
            }
        }
    }

    @Override
    @SuppressWarnings("deprecation")
    public void collectParts(final RandomSource randomSource, final List<BlockModelPart> parts) {
        // no op
    }

    @Override
    @SuppressWarnings("deprecation")
    public TextureAtlasSprite particleIcon() {
        return particleMaterial;
    }

    private void collectCorePart(final QuadEmitter emitter, final Predicate<@Nullable Direction> cullTest) {
        modelBaker.compute(new CoreSharedOperationKey(color)).emitQuads(emitter, cullTest);
    }

    public static BlockModelRotation getRotation(final Direction direction) {
        return switch (direction) {
            case NORTH -> BlockModelRotation.X0_Y0;
            case SOUTH -> BlockModelRotation.X0_Y180;
            case EAST -> BlockModelRotation.X0_Y90;
            case WEST -> BlockModelRotation.X0_Y270;
            case UP -> BlockModelRotation.X270_Y0;
            case DOWN -> BlockModelRotation.X90_Y0;
        };
    }

    private record SharedOperationKey(DyeColor color, CableConnections connections)
        implements ModelBaker.SharedOperationKey<List<BlockModelPart>> {
        @Override
        public List<BlockModelPart> compute(final ModelBaker modelBaker) {
            final List<BlockModelPart> parts = new ArrayList<>();
            parts.add(modelBaker.compute(new CoreSharedOperationKey(color)));
            final ResourceLocation extensionModel = createIdentifier("block/cable/extension/" + color.getName());
            for (final Direction direction : Direction.values()) {
                if (connections.isConnected(direction)) {
                    parts.add(SimpleModelWrapper.bake(modelBaker, extensionModel, getRotation(direction)));
                }
            }
            return parts;
        }
    }

    private record CoreSharedOperationKey(DyeColor color)
        implements ModelBaker.SharedOperationKey<BlockModelPart> {
        @Override
        public BlockModelPart compute(final ModelBaker modelBaker) {
            return SimpleModelWrapper.bake(modelBaker, createIdentifier("block/cable/core/" + color.getName()),
                BlockModelRotation.X0_Y0);
        }
    }
}
