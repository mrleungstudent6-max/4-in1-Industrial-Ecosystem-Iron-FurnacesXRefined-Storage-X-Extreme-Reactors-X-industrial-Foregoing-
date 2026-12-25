// Modified for Industrial Nexus (2026-12): changed for Minecraft 1.21.11.
package com.refinedmods.refinedstorage.neoforge.networking;

import com.refinedmods.refinedstorage.common.constructordestructor.AbstractConstructorDestructorBlock;
import com.refinedmods.refinedstorage.common.support.AbstractDirectionalBlock;

import net.minecraft.client.renderer.block.model.BlockModelPart;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.renderer.block.model.SimpleModelWrapper;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

class ActiveInactiveCablePart implements CablePart {
    private final ResourceLocation activeModel;
    private final ResourceLocation inactiveModel;

    ActiveInactiveCablePart(final ResourceLocation activeModel, final ResourceLocation inactiveModel) {
        this.activeModel = activeModel;
        this.inactiveModel = inactiveModel;
    }

    @Override
    public ModelBaker.@Nullable SharedOperationKey<BlockModelPart> getKey(final BlockState state) {
        if (state.getBlock() instanceof AbstractDirectionalBlock<?> directionalBlock
            && directionalBlock.getDirection(state) instanceof Direction direction) {
            return new OperationKey(direction, isActive(state) ? activeModel : inactiveModel);
        }
        return null;
    }

    private boolean isActive(final BlockState state) {
        if (state.hasProperty(AbstractConstructorDestructorBlock.ACTIVE)) {
            return state.getValue(AbstractConstructorDestructorBlock.ACTIVE);
        }
        return false;
    }

    private record OperationKey(Direction direction, ResourceLocation model)
        implements ModelBaker.SharedOperationKey<BlockModelPart> {
        @Override
        public BlockModelPart compute(final ModelBaker modelBaker) {
            return SimpleModelWrapper.bake(modelBaker, model, CableBlockStateModel.getRotation(direction));
        }
    }
}
