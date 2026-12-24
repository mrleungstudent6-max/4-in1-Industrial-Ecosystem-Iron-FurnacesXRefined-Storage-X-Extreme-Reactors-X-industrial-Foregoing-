// Modified for Industrial Nexus (2026-12): changed for Minecraft 1.21.11.
package com.refinedmods.refinedstorage.fabric.storage.portablegrid;

import com.refinedmods.refinedstorage.common.api.RefinedStorageClientApi;

import com.mojang.serialization.MapCodec;
import net.fabricmc.fabric.api.client.model.loading.v1.CustomUnbakedBlockStateModel;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.block.model.BlockStateModel;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelDebugName;

import static com.refinedmods.refinedstorage.common.util.IdentifierUtil.createIdentifier;

public class PortableGridUnbakedBlockStateModel implements CustomUnbakedBlockStateModel {
    public static final MapCodec<PortableGridUnbakedBlockStateModel> MODEL_CODEC =
        MapCodec.unit(PortableGridUnbakedBlockStateModel::new);

    @Override
    public MapCodec<? extends CustomUnbakedBlockStateModel> codec() {
        return MODEL_CODEC;
    }

    @Override
    public BlockStateModel bake(final ModelBaker modelBaker) {
        final ModelDebugName debugName = getClass()::toString;
        final TextureAtlasSprite particleMaterial = modelBaker.sprites().get(
            new Material(TextureAtlas.LOCATION_BLOCKS, createIdentifier("block/portable_grid/portable_grid_1")),
            debugName
        );
        return new PortableGridBlockStateModel(particleMaterial, modelBaker);
    }

    @Override
    public void resolveDependencies(final Resolver resolver) {
        resolver.markDependency(PortableGridRenderingProperties.ACTIVE_MODEL);
        resolver.markDependency(PortableGridRenderingProperties.INACTIVE_MODEL);
        RefinedStorageClientApi.INSTANCE.getDiskModels().forEach(resolver::markDependency);
    }
}
