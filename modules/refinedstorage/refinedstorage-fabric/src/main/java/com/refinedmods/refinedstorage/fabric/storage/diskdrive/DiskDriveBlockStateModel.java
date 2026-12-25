// Modified for Industrial Nexus (2026-12): changed for Minecraft 1.21.11.
package com.refinedmods.refinedstorage.fabric.storage.diskdrive;

import com.refinedmods.refinedstorage.api.storage.StorageState;
import com.refinedmods.refinedstorage.common.api.RefinedStorageClientApi;
import com.refinedmods.refinedstorage.common.storage.Disk;
import com.refinedmods.refinedstorage.common.support.ComposedModelState;
import com.refinedmods.refinedstorage.common.support.direction.OrientedDirection;
import com.refinedmods.refinedstorage.common.support.direction.OrientedDirectionType;
import com.refinedmods.refinedstorage.common.util.ClientPlatformUtil;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Predicate;

import com.mojang.math.Transformation;
import net.fabricmc.fabric.api.renderer.v1.mesh.QuadEmitter;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.client.renderer.block.model.BlockStateModel;
import net.minecraft.client.renderer.block.model.BlockModelPart;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.renderer.block.model.SimpleModelWrapper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import org.jspecify.annotations.Nullable;

class DiskDriveBlockStateModel implements BlockStateModel {
    private static final Disk[] NO_DISKS = new Disk[0];

    private final TextureAtlasSprite particleMaterial;
    private final ModelBaker modelBaker;

    DiskDriveBlockStateModel(final TextureAtlasSprite particleMaterial, final ModelBaker modelBaker) {
        this.particleMaterial = particleMaterial;
        this.modelBaker = modelBaker;
    }

    @Override
    public void emitQuads(final QuadEmitter emitter, final BlockAndTintGetter level, final BlockPos pos,
                          final BlockState state, final RandomSource random,
                          final Predicate<@Nullable Direction> cullTest) {
        final EnumProperty<OrientedDirection> property = OrientedDirectionType.INSTANCE.getProperty();
        if (!state.hasProperty(property)) {
            return;
        }
        final OrientedDirection direction = state.getValue(property);
        final Object renderData = level.getBlockEntityRenderData(pos);
        if (!(renderData instanceof Disk[] disks)) {
            modelBaker.compute(new DiskDriveOperationKey(direction, NO_DISKS))
                .forEach(part -> part.emitQuads(emitter, cullTest));
            return;
        }
        modelBaker.compute(new DiskDriveOperationKey(direction, disks))
            .forEach(part -> part.emitQuads(emitter, cullTest));
    }

    @Override
    @Nullable
    public Object createGeometryKey(final BlockAndTintGetter level, final BlockPos pos,
                                    final BlockState state, final RandomSource random) {
        final EnumProperty<OrientedDirection> property = OrientedDirectionType.INSTANCE.getProperty();
        if (!state.hasProperty(property)) {
            return null;
        }
        final OrientedDirection direction = state.getValue(property);
        final Object renderData = level.getBlockEntityRenderData(pos);
        if (!(renderData instanceof Disk[] disks)) {
            return new DiskDriveOperationKey(direction, NO_DISKS);
        }
        return new DiskDriveOperationKey(direction, disks);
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

    private record DiskDriveOperationKey(OrientedDirection direction, Disk[] disks)
        implements ModelBaker.SharedOperationKey<List<BlockModelPart>> {
        @Override
        public List<BlockModelPart> compute(final ModelBaker modelBaker) {
            final List<BlockModelPart> parts = new ArrayList<>();
            parts.add(SimpleModelWrapper.bake(modelBaker, DiskDriveRenderingProperties.BASE_MODEL,
                ClientPlatformUtil.getRotation(direction)));
            for (int i = 0; i < disks.length; ++i) {
                final BlockModelPart diskPart = getDisk(modelBaker, i);
                if (diskPart != null) {
                    parts.add(diskPart);
                }
            }
            return parts;
        }

        @Nullable
        private BlockModelPart getDisk(final ModelBaker modelBaker, final int i) {
            if (disks[i].state() == StorageState.NONE) {
                return null;
            }
            final ResourceLocation model = RefinedStorageClientApi.INSTANCE.getDiskModelsByItem().get(disks[i].item());
            if (model == null) {
                return null;
            }
            final ModelState modelState = new ComposedModelState(
                ClientPlatformUtil.getRotation(direction),
                new Transformation(DiskDriveRenderingProperties.TRANSLATIONS[i], null, null, null)
            );
            return SimpleModelWrapper.bake(modelBaker, model, modelState);
        }

        @Override
        public boolean equals(@Nullable final Object o) {
            if (this == o) {
                return true;
            }
            if (o == null || getClass() != o.getClass()) {
                return false;
            }
            final DiskDriveOperationKey that = (DiskDriveOperationKey) o;
            if (direction != that.direction) {
                return false;
            }
            return Arrays.equals(disks, that.disks);
        }

        @Override
        public int hashCode() {
            int result = direction.hashCode();
            result = 31 * result + Arrays.hashCode(disks);
            return result;
        }

        @Override
        public String toString() {
            return "DiskDriveOperationKey{"
                + "direction=" + direction
                + ", disks=" + Arrays.toString(disks)
                + '}';
        }
    }
}
