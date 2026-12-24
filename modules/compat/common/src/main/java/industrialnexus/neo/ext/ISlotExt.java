package industrialnexus.neo.ext;

import net.minecraft.world.inventory.Slot;

public interface ISlotExt {
    default int getSlotIndex() { return ((Slot) this).getContainerSlot(); }
}
