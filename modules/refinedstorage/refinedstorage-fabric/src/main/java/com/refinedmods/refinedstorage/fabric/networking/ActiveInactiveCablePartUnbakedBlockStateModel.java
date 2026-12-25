// Modified for Industrial Nexus (2026-12): changed for Minecraft 1.21.11.
package com.refinedmods.refinedstorage.fabric.networking;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.fabricmc.fabric.api.client.model.loading.v1.CustomUnbakedBlockStateModel;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.block.model.BlockStateModel;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelDebugName;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.DyeColor;

import static com.refinedmods.refinedstorage.common.util.IdentifierUtil.createIdentifier;

public class ActiveInactiveCablePartUnbakedBlockStateModel implements CustomUnbakedBlockStateModel {
    public static final MapCodec<ActiveInactiveCablePartUnbakedBlockStateModel> MODEL_CODEC =
        RecordCodecBuilder.mapCodec(instance -> instance.group(
            DyeColor.CODEC.fieldOf("color").forGetter(model -> model.color),
            ResourceLocation.CODEC.fieldOf("active_part_model").forGetter(model -> model.activePartModel),
            ResourceLocation.CODEC.fieldOf("inactive_part_model").forGetter(model -> model.inactivePartModel)
        ).apply(instance, ActiveInactiveCablePartUnbakedBlockStateModel::new));

    private final DyeColor color;
    private final ResourceLocation activePartModel;
    private final ResourceLocation inactivePartModel;
    private final ResourceLocation coreModel;
    private final ResourceLocation extensionModel;

    public ActiveInactiveCablePartUnbakedBlockStateModel(final DyeColor color,
                                                         final ResourceLocation activePartModel,
                                                         final ResourceLocation inactivePartModel) {
        this.color = color;
        this.activePartModel = activePartModel;
        this.inactivePartModel = inactivePartModel;
        this.coreModel = createIdentifier("block/cable/core/" + color.getName());
        this.extensionModel = createIdentifier("block/cable/extension/" + color.getName());
    }

    @Override
    public void resolveDependencies(final Resolver resolver) {
        resolver.markDependency(coreModel);
        resolver.markDependency(extensionModel);
        resolver.markDependency(activePartModel);
        resolver.markDependency(inactivePartModel);
    }

    @Override
    public MapCodec<? extends CustomUnbakedBlockStateModel> codec() {
        return MODEL_CODEC;
    }

    @Override
    @SuppressWarnings("deprecation")
    public BlockStateModel bake(final ModelBaker modelBaker) {
        final ModelDebugName debugName = getClass()::toString;
        final TextureAtlasSprite particleMaterial = modelBaker.sprites().get(
            new Material(TextureAtlas.LOCATION_BLOCKS, createIdentifier("block/cable/" + color.getName())),
            debugName
        );
        return new CableBlockStateModel(particleMaterial, modelBaker, color,
            new ActiveInactiveCablePart(activePartModel, inactivePartModel));
    }
}
