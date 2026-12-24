package industrialnexus.oldest;

import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.base.SingleVariantStorage;

/** One item, as newer versions of Fabric have it. */
public abstract class SingleItemStorage extends SingleVariantStorage<ItemVariant> {
    @Override
    protected final ItemVariant getBlankVariant() { return ItemVariant.blank(); }
}
