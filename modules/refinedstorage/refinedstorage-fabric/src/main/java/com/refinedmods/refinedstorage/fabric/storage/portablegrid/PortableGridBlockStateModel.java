// Modified for Industrial Nexus (2026-12): changed for Minecraft 1.21.11.
package com.refinedmods.refinedstorage.fabric.storage.portablegrid;

import com.refinedmods.refinedstorage.api.storage.StorageState;
import com.refinedmods.refinedstorage.common.api.RefinedStorageClientApi;
import com.refinedmods.refinedstorage.common.storage.Disk;
import com.refinedmods.refinedstorage.common.storage.portablegrid.PortableGridBlock;
import com.refinedmods.refinedstorage.common.support.ComposedModelState;
import com.refinedmods.refinedstorage.common.support.direction.OrientedDirection;
import com.refinedmods.refinedstorage.common.support.direction.OrientedDirectionType;
import com.refinedmods.refinedstorage.common.util.ClientPlatformUtil;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

import com.mojang.math.OctahedralGroup;
import com.mojang.math.Transformation;
import net.fabricmc.fabric.api.renderer.v1.mesh.QuadEmitter;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.client.resources.model.BlockModelRotation;
import net.minecraft.client.renderer.block.model.BlockStateModel;
import net.minecraft.client.renderer.block.model.BlockModelPart;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.renderer.block.model.SimpleModelWrapper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import org.joml.Vector3f;
import org.jspecify.annotations.Nullable;

class PortableGridBlockStateModel implements BlockStateModel {
    private static final Disk NO_DISK = new Disk(null, StorageState.NONE);
    private static final Vector3f MOVE_TO_DISK_LOCATION = new Vector3f(0, -12 / 16F, 9 / 16F);

    private final TextureAtlasSprite particleMaterial;
    private final ModelBaker modelBaker;

    PortableGridBlockStateModel(final TextureAtlasSprite particleMaterial, final ModelBaker modelBaker) {
        this.particleMaterial = particleMaterial;
        this.modelBaker = modelBaker;
    }

    @Override
    public void emitQuads(final QuadEmitter emitter, final BlockAndTintGetter level, final BlockPos pos,
                          final BlockState state,
                          final RandomSource random, final Predicate<@Nullable Direction> cullTest) {
        final EnumProperty<OrientedDirection> property = OrientedDirectionType.INSTANCE.getProperty();
        if (!state.hasProperty(property)) {
            return;
        }
        final OrientedDirection direction = state.getValue(property);
        final boolean active = state.hasProperty(PortableGridBlock.ACTIVE)
            && state.getValue(PortableGridBlock.ACTIVE);
        if (!(level.getBlockEntityRenderData(pos) instanceof Disk disk)) {
            modelBaker.compute(new PortableGridOperationKey(direction, active, NO_DISK))
                .forEach(part -> part.emitQuads(emitter, cullTest));
            return;
        }
        modelBaker.compute(new PortableGridOperationKey(direction, active, disk))
            .forEach(part -> part.emitQuads(emitter, cullTest));
    }

    @Override
    @SuppressWarnings("deprecation")
    public void collectParts(final RandomSource randomSource, final List<BlockModelPart> list) {
        // no op
    }

    @Override
    @SuppressWarnings("deprecation")
    public TextureAtlasSprite particleIcon() {
        return particleMaterial;
    }

    private record PortableGridOperationKey(OrientedDirection direction, boolean active, Disk disk)
        implements ModelBaker.SharedOperationKey<List<BlockModelPart>> {
        @Override
        public List<BlockModelPart> compute(final ModelBaker modelBaker) {
            final List<BlockModelPart> parts = new ArrayList<>();
            final Identifier model = active
                ? PortableGridRenderingProperties.ACTIVE_MODEL
                : PortableGridRenderingProperties.INACTIVE_MODEL;
            parts.add(SimpleModelWrapper.bake(modelBaker, model, ClientPlatformUtil.getRotation(direction)));
            final BlockModelPart diskPart = getDisk(modelBaker);
            if (diskPart != null) {
                parts.add(diskPart);
            }
            return parts;
        }

        @Nullable
        private BlockModelPart getDisk(final ModelBaker modelBaker) {
            if (disk.state() == StorageState.NONE) {
                return null;
            }
            final Identifier model = RefinedStorageClientApi.INSTANCE.getDiskModelsByItem().get(disk.item());
            if (model == null) {
                return null;
            }
            final ModelState baseState = new ComposedModelState(
                ClientPlatformUtil.getRotation(direction),
                new Transformation(MOVE_TO_DISK_LOCATION, null, null, null)
            );
            return SimpleModelWrapper.bake(modelBaker, model, rotateToDiskSide(baseState));
        }

        private static ModelState rotateToDiskSide(final ModelState baseState) {
            return new ComposedModelState(
                baseState,
                BlockModelRotation.get(OctahedralGroup.ROT_90_Y_POS).transformation()
            );
        }
    }
}
