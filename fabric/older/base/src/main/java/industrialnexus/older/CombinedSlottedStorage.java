package industrialnexus.older;

import java.util.List;
import net.fabricmc.fabric.api.transfer.v1.storage.base.CombinedStorage;
import net.fabricmc.fabric.api.transfer.v1.storage.base.SingleSlotStorage;

public class CombinedSlottedStorage<T, S extends SingleSlotStorage<T>> extends CombinedStorage<T, S> implements SlottedStorage<T> {
    public CombinedSlottedStorage(List<S> parts) { super(parts); }

    @Override
    public int getSlotCount() { return parts.size(); }

    @Override
    public SingleSlotStorage<T> getSlot(int slot) { return parts.get(slot); }
}
