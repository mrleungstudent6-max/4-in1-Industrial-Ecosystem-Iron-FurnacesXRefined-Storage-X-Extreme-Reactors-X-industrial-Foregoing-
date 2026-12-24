package industrialnexus.neo.fabric;

import industrialnexus.neo.neoforge.transfer.ResourceHandler;
import industrialnexus.neo.neoforge.transfer.resource.Resource;
import industrialnexus.neo.neoforge.transfer.transaction.TransactionContext;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.transfer.v1.storage.SlottedStorage;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageView;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;

/** A storage of another mod, for the bundled mods. */
record StorageHandler<T extends Resource, V>(Storage<V> storage, Kind<T, V> kind) implements ResourceHandler<T> {
    private interface Move { long run(long amount, net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext transaction); }

    private List<? extends StorageView<V>> views() {
        if (storage instanceof SlottedStorage<V> slotted) return slotted.getSlots();
        List<StorageView<V>> views = new ArrayList<>();
        storage.forEach(views::add);
        return views;
    }

    /** Only whole units are moved. */
    private int move(int amount, TransactionContext context, Move move) {
        if (amount <= 0 || !Transactions.ready()) return 0;
        var parent = Transactions.toFabric(context);
        long moved;
        try (Transaction nested = parent.openNested()) {
            moved = move.run((long) amount * kind.unit(), nested);
            if (moved % kind.unit() == 0) {
                nested.commit();
                return (int) (moved / kind.unit());
            }
        }
        long whole = moved - moved % kind.unit();
        if (whole == 0) return 0;
        try (Transaction nested = parent.openNested()) {
            if (move.run(whole, nested) != whole) return 0;
            nested.commit();
            return (int) (whole / kind.unit());
        }
    }

    @Override
    public int size() { return storage instanceof SlottedStorage<V> slotted ? slotted.getSlotCount() : Math.max(1, views().size()); }

    @Override
    public T getResource(int index) {
        var views = views();
        return kind.toResource().apply(index < views.size() ? views.get(index).getResource() : kind.blank());
    }

    @Override
    public long getAmountAsLong(int index) {
        var views = views();
        return index < views.size() ? views.get(index).getAmount() / kind.unit() : 0;
    }

    @Override
    public long getCapacityAsLong(int index, T resource) {
        var views = views();
        return index < views.size() ? views.get(index).getCapacity() / kind.unit() : 0;
    }

    @Override
    public boolean isValid(int index, T resource) { return storage.supportsInsertion(); }

    @Override
    public int insert(int index, T resource, int amount, TransactionContext transaction) {
        V variant = kind.toVariant().apply(resource);
        if (storage instanceof SlottedStorage<V> slotted) return move(amount, transaction, (max, tx) -> slotted.getSlot(index).insert(variant, max, tx));
        return index == 0 ? insert(resource, amount, transaction) : 0;
    }

    @Override
    public int insert(T resource, int amount, TransactionContext transaction) {
        V variant = kind.toVariant().apply(resource);
        return move(amount, transaction, (max, tx) -> storage.insert(variant, max, tx));
    }

    @Override
    public int extract(int index, T resource, int amount, TransactionContext transaction) {
        var views = views();
        if (index >= views.size()) return 0;
        V variant = kind.toVariant().apply(resource);
        return move(amount, transaction, (max, tx) -> views.get(index).extract(variant, max, tx));
    }

    @Override
    public int extract(T resource, int amount, TransactionContext transaction) {
        V variant = kind.toVariant().apply(resource);
        return move(amount, transaction, (max, tx) -> storage.extract(variant, max, tx));
    }
}
