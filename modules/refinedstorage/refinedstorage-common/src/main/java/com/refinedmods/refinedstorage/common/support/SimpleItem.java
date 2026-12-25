// Modified for Industrial Nexus (2026-12): ported to Minecraft 1.21.10.
package com.refinedmods.refinedstorage.common.support;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;

public final class SimpleItem extends Item {
    public SimpleItem(final ResourceLocation id) {
        super(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id)));
    }
}
