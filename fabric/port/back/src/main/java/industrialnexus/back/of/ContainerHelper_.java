package industrialnexus.back.of;

import industrialnexus.back.Back;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;

@SuppressWarnings({"unchecked", "rawtypes"})
public final class ContainerHelper_ {
    private ContainerHelper_() {}

    public static CompoundTag saveAllItems(CompoundTag tag, NonNullList items, HolderLookup.Provider registries) {
        ListTag list = new ListTag();
        for (int i = 0; i < items.size(); i++) {
            ItemStack stack = (ItemStack) items.get(i);
            if (stack.isEmpty()) continue;
            CompoundTag item = (CompoundTag) ItemStack_.save(stack, registries);
            item.putInt("Slot", i);
            list.add(item);
        }
        tag.put("Items", list);
        return tag;
    }

    public static void loadAllItems(CompoundTag tag, NonNullList items, HolderLookup.Provider registries) {
        for (Tag t : tag.getList("Items", Tag.TAG_COMPOUND)) {
            CompoundTag item = (CompoundTag) t;
            int slot = item.getInt("Slot");
            if (slot >= 0 && slot < items.size()) items.set(slot, ItemStack_.parseOptional(registries, item));
        }
    }
}
