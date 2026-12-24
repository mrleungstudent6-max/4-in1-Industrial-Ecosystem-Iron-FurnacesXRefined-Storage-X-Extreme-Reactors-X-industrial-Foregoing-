package industrialnexus.older.of;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorItem;

public final class ArmorItem_ {
    private ArmorItem_() {}

    public static EquipmentSlot getEquipmentSlot(ArmorItem item) { return item.getSlot(); }
}
