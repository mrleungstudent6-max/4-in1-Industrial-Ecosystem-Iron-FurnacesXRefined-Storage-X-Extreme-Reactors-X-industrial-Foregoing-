package industrialnexus.neo.fabric;

import industrialnexus.neo.neoforge.transfer.ResourceHandler;
import industrialnexus.neo.neoforge.transfer.resource.Resource;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.fabricmc.fabric.api.transfer.v1.storage.SlottedStorage;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageView;
import net.fabricmc.fabric.api.transfer.v1.storage.base.SingleSlotStorage;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;

/** The storage of a bundled mod, for other mods. */
record HandlerStorage<T extends Resource, V>(ResourceHandler<T> handler, Kind<T, V> kind) implements SlottedStorage<V> {
    private int whole(long amount) { return (int) Math.min(Integer.MAX_VALUE, amount / kind.unit()); }

    @Override
    public long insert(V variant, long amount, TransactionContext transaction) {
        T resource = kind.toResource().apply(variant);
        int whole = whole(amount);
        return resource.isEmpty() || whole <= 0 ? 0 : (long) handler.insert(resource, whole, Transactions.toNeo(transaction)) * kind.unit();
    }

    @Override
    public long extract(V variant, long amount, TransactionContext transaction) {
        T resource = kind.toResource().apply(variant);
        int whole = whole(amount);
        return resource.isEmpty() || whole <= 0 ? 0 : (long) handler.extract(resource, whole, Transactions.toNeo(transaction)) * kind.unit();
    }

    @Override
    public int getSlotCount() { return handler.size(); }

    @Override
    public SingleSlotStorage<V> getSlot(int slot) { return new Slot(slot); }

    @Override
    public Iterator<StorageView<V>> iterator() {
        List<StorageView<V>> views = new ArrayList<>();
        for (int i = 0; i < handler.size(); i++) views.add(new Slot(i));
        return views.iterator();
    }

    private final class Slot implements SingleSlotStorage<V> {
        private final int index;

        private Slot(int index) { this.index = index; }

        @Override
        public long insert(V variant, long amount, TransactionContext transaction) {
            T resource = kind.toResource().apply(variant);
            int whole = whole(amount);
            return resource.isEmpty() || whole <= 0 ? 0 : (long) handler.insert(index, resource, whole, Transactions.toNeo(transaction)) * kind.unit();
        }

        @Override
        public long extract(V variant, long amount, TransactionContext transaction) {
            T resource = kind.toResource().apply(variant);
            int whole = whole(amount);
            return resource.isEmpty() || whole <= 0 ? 0 : (long) handler.extract(index, resource, whole, Transactions.toNeo(transaction)) * kind.unit();
        }

        @Override
        public boolean isResourceBlank() { return handler.getResource(index).isEmpty(); }

        @Override
        public V getResource() { return kind.toVariant().apply(handler.getResource(index)); }

        @Override
        public long getAmount() { return handler.getAmountAsLong(index) * kind.unit(); }

        @Override
        public long getCapacity() { return handler.getCapacityAsLong(index, handler.getResource(index)) * kind.unit(); }
    }
}
