package industrialnexus.older;

import java.util.List;
import java.util.stream.IntStream;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.base.SingleSlotStorage;

public interface SlottedStorage<T> extends Storage<T> {
    int getSlotCount();

    SingleSlotStorage<T> getSlot(int slot);

    default List<SingleSlotStorage<T>> getSlots() { return IntStream.range(0, getSlotCount()).mapToObj(this::getSlot).toList(); }
}
