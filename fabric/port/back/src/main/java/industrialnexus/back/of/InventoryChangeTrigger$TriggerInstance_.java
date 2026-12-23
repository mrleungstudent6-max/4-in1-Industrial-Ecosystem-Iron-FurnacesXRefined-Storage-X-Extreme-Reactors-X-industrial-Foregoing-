package industrialnexus.back.of;

import net.minecraft.advancements.Criterion;
import net.minecraft.advancements.critereon.InventoryChangeTrigger;
import net.minecraft.advancements.critereon.ItemPredicate;

public final class InventoryChangeTrigger$TriggerInstance_ {
    private InventoryChangeTrigger$TriggerInstance_() {}

    public static Criterion hasItems(ItemPredicate[] items) { return new Criterion(InventoryChangeTrigger.TriggerInstance.hasItems(items)); }
}
