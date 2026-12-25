// Written for Industrial Nexus (2026-12).
package com.refinedmods.refinedstorage.common.past;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.block.entity.BlockEntityType;

/** What an item keeps of a block entity. In this Minecraft the type is part of the tag. */
public final class BlockEntityTags {
    private BlockEntityTags() {
    }

    public static void set(ItemStack stack, BlockEntityType<?> type, CompoundTag tag) {
        tag.putString("id", BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(type).toString());
        stack.set(DataComponents.BLOCK_ENTITY_DATA, CustomData.of(tag));
    }
}
