package industrialnexus.neo.fabric;

import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.base.SingleVariantStorage;
import net.minecraft.world.item.ItemStack;

/** An item outside of any inventory, which its own mod may change. */
final class ItemSlot extends SingleVariantStorage<ItemVariant> {
    private final ItemStack origin;

    ItemSlot(ItemStack stack) {
        origin = stack;
        variant = ItemVariant.of(stack);
        amount = stack.getCount();
    }

    @Override
    protected ItemVariant getBlankVariant() { return ItemVariant.blank(); }

    @Override
    protected long getCapacity(ItemVariant variant) { return 64; }

    ItemStack stack() { return variant.toStack((int) amount); }

    /** NeoForge changes the stack itself where it can, so do the same as long as it stays the same item. */
    @Override
    protected void onFinalCommit() {
        if (!origin.isEmpty() && variant.getItem() == origin.getItem() && amount == origin.getCount()) origin.applyComponents(variant.getComponents());
    }
}
