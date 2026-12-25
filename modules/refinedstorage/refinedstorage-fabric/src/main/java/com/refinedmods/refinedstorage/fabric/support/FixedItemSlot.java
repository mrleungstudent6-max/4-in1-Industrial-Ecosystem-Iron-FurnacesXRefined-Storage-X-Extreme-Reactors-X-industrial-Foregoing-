// Written for Industrial Nexus (2026-12).
package com.refinedmods.refinedstorage.fabric.support;

import net.fabricmc.fabric.api.transfer.v1.context.ContainerItemContext;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.base.SingleVariantStorage;
import net.minecraft.world.item.ItemStack;

/** Says what an item is to look something up for it. The transfer API of 1.19 and 1.19.1 has nothing for this yet. */
public final class FixedItemSlot extends SingleVariantStorage<ItemVariant> {
    private FixedItemSlot(final ItemStack stack) {
        this.variant = ItemVariant.of(stack);
        this.amount = stack.getCount();
    }

    public static ContainerItemContext context(final ItemStack stack) {
        return ContainerItemContext.ofSingleSlot(new FixedItemSlot(stack));
    }

    @Override
    protected ItemVariant getBlankVariant() {
        return ItemVariant.blank();
    }

    @Override
    protected long getCapacity(final ItemVariant variant) {
        return variant.getItem().getDefaultMaxStackSize();
    }
}
