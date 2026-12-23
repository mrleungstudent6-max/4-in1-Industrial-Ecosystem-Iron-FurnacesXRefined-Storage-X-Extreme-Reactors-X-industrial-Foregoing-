package industrialnexus.extremereactors.machine;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.ItemStackHandler;

import java.util.ArrayList;
import java.util.List;

/** The slots of a part. */
public class Items extends ItemStackHandler {
    public Items(int size) {
        super(size);
    }

    public int count(int slot) {
        return getStackInSlot(slot).getCount();
    }

    public void setCount(int slot, int count) {
        setStackInSlot(slot, count <= 0 ? ItemStack.EMPTY : getStackInSlot(slot).copyWithCount(count));
    }

    public List<ItemStack> copyToList() {
        List<ItemStack> list = new ArrayList<>();
        for (int i = 0; i < getSlots(); i++) {
            list.add(getStackInSlot(i).copy());
        }
        return list;
    }
}
