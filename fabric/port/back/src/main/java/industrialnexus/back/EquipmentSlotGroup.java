package industrialnexus.back;

import net.minecraft.world.entity.EquipmentSlot;
import org.jetbrains.annotations.Nullable;

public enum EquipmentSlotGroup {
    ANY(null), MAINHAND(EquipmentSlot.MAINHAND);

    private final @Nullable EquipmentSlot slot;

    EquipmentSlotGroup(@Nullable EquipmentSlot slot) { this.slot = slot; }

    public boolean test(EquipmentSlot slot) { return this.slot == null || this.slot == slot; }
}
