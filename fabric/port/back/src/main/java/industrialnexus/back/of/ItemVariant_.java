package industrialnexus.back.of;

import industrialnexus.back.DataComponentPatch;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.minecraft.world.level.ItemLike;

public final class ItemVariant_ {
    private ItemVariant_() {}

    public static DataComponentPatch getComponents(ItemVariant variant) { return DataComponentPatch.of(variant.getItem(), variant.copyNbt()); }

    public static ItemVariant of(ItemLike item, DataComponentPatch patch) { return ItemVariant.of(item, patch.copyTag(item.asItem())); }
}
