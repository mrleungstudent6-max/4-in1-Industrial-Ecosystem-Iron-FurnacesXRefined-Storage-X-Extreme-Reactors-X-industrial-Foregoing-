package industrialnexus.neo.fabric;

import industrialnexus.neo.neoforge.items.IItemHandler;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.SlottedStorage;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageView;
import net.fabricmc.fabric.api.transfer.v1.storage.base.CombinedSlottedStorage;
import net.fabricmc.fabric.api.transfer.v1.storage.base.SingleSlotStorage;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import net.fabricmc.fabric.api.transfer.v1.transaction.base.SnapshotParticipant;
import net.minecraft.world.item.ItemStack;

/** Items on both sides. */
final class Items {
    private static final Transactions.Shared<IItemHandler, Exposed> SHARED = new Transactions.Shared<>(Exposed::new);
    private Items() {}

    /** The inventory of a bundled mod, for other mods. */
    static Storage<ItemVariant> expose(IItemHandler handler) {
        if (handler instanceof Foreign foreign) return foreign.storage;
        Exposed storage = SHARED.get(handler);
        storage.resize();
        return storage;
    }

    /** The inventory of another mod or of vanilla, for the bundled mods. */
    record Foreign(Storage<ItemVariant> storage) implements IItemHandler {
        private List<? extends StorageView<ItemVariant>> views() {
            if (storage instanceof SlottedStorage<ItemVariant> slotted) return slotted.getSlots();
            List<StorageView<ItemVariant>> views = new ArrayList<>();
            storage.forEach(views::add);
            return views;
        }

        /** A storage without slots gets an empty one in the end, where things are put in. */
        @Override
        public int getSlots() { return storage instanceof SlottedStorage<ItemVariant> slotted ? slotted.getSlotCount() : views().size() + 1; }

        @Override
        public ItemStack getStackInSlot(int slot) {
            var views = views();
            if (slot >= views.size() || views.get(slot).isResourceBlank()) return ItemStack.EMPTY;
            return views.get(slot).getResource().toStack((int) Math.min(Integer.MAX_VALUE, views.get(slot).getAmount()));
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            if (stack.isEmpty()) return ItemStack.EMPTY;
            ItemVariant variant = ItemVariant.of(stack);
            int moved = Transactions.move(stack.getCount(), 1, simulate, (max, tx) -> storage instanceof SlottedStorage<ItemVariant> slotted ? slotted.getSlot(slot).insert(variant, max, tx) : storage.insert(variant, max, tx));
            return moved == 0 ? stack : stack.copyWithCount(stack.getCount() - moved);
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            var views = views();
            if (slot >= views.size() || views.get(slot).isResourceBlank()) return ItemStack.EMPTY;
            ItemVariant variant = views.get(slot).getResource();
            int moved = Transactions.move(Math.min(amount, variant.getItem().getDefaultMaxStackSize()), 1, simulate, (max, tx) -> views.get(slot).extract(variant, max, tx));
            return moved == 0 ? ItemStack.EMPTY : variant.toStack(moved);
        }

        @Override
        public int getSlotLimit(int slot) {
            var views = views();
            return slot < views.size() ? (int) Math.min(Integer.MAX_VALUE, views.get(slot).getCapacity()) : 64;
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) { return storage.supportsInsertion(); }
    }

    private static final class Exposed extends CombinedSlottedStorage<ItemVariant, Slot> {
        private final IItemHandler handler;

        private Exposed(IItemHandler handler) {
            super(new ArrayList<>());
            this.handler = handler;
        }

        private void resize() {
            int size = handler.getSlots();
            while (parts.size() < size) parts.add(new Slot(handler, parts.size()));
            while (parts.size() > size) parts.removeLast();
        }
    }

    private record Pending(ItemVariant variant, int change) {
        private static final Pending NONE = new Pending(ItemVariant.blank(), 0);
    }

    /** What a transaction does to a slot is only tried at first and done when the transaction is sure to stay. */
    private static final class Slot extends SnapshotParticipant<Pending> implements SingleSlotStorage<ItemVariant> {
        private final IItemHandler handler;
        private final int slot;
        private Pending pending = Pending.NONE;

        private Slot(IItemHandler handler, int slot) {
            this.handler = handler;
            this.slot = slot;
        }

        private ItemStack stack() { return slot < handler.getSlots() ? handler.getStackInSlot(slot) : ItemStack.EMPTY; }

        private void change(ItemVariant variant, int by, TransactionContext transaction) {
            updateSnapshots(transaction);
            pending = pending.change + by == 0 ? Pending.NONE : new Pending(variant, pending.change + by);
        }

        @Override
        public long insert(ItemVariant variant, long max, TransactionContext transaction) {
            if (variant.isBlank() || max <= 0 || pending.change != 0 && !pending.variant.equals(variant)) return 0;
            int amount = (int) Math.min(1 << 20, max);
            // Back into the place where it was taken from.
            if (pending.change < 0) amount = Math.min(amount, -pending.change);
            else {
                int total = pending.change + amount;
                amount = total - handler.insertItem(slot, variant.toStack(total), true).getCount() - pending.change;
            }
            if (amount <= 0) return 0;
            change(variant, amount, transaction);
            return amount;
        }

        @Override
        public long extract(ItemVariant variant, long max, TransactionContext transaction) {
            if (variant.isBlank() || max <= 0 || pending.change != 0 && !pending.variant.equals(variant)) return 0;
            int amount = (int) Math.min(1 << 20, max);
            if (pending.change > 0) amount = Math.min(amount, pending.change);
            else {
                ItemStack taken = handler.extractItem(slot, amount - pending.change, true);
                if (!variant.matches(taken)) return 0;
                amount = Math.min(amount, taken.getCount() + pending.change);
            }
            if (amount <= 0) return 0;
            change(variant, -amount, transaction);
            return amount;
        }

        @Override
        public boolean isResourceBlank() { return getResource().isBlank(); }

        @Override
        public ItemVariant getResource() {
            ItemStack stack = stack();
            if (stack.isEmpty() && pending.change > 0) return pending.variant;
            return stack.getCount() + pending.change <= 0 ? ItemVariant.blank() : ItemVariant.of(stack);
        }

        @Override
        public long getAmount() { return Math.max(0, stack().getCount() + pending.change); }

        @Override
        public long getCapacity() { return handler.getSlotLimit(slot); }

        @Override
        protected Pending createSnapshot() { return pending; }

        @Override
        protected void readSnapshot(Pending snapshot) { pending = snapshot; }

        @Override
        protected void onFinalCommit() {
            Pending done = pending;
            pending = Pending.NONE;
            if (done.change > 0) {
                ItemStack rest = handler.insertItem(slot, done.variant.toStack(done.change), false);
                if (!rest.isEmpty()) FabricMain.LOGGER.warn("{} took less than it said: {} lost", handler, rest);
            }
            for (int left = -done.change; left > 0; ) {
                ItemStack taken = handler.extractItem(slot, left, false);
                if (taken.isEmpty()) {
                    FabricMain.LOGGER.warn("{} gave less than it said: {} of {}", handler, left, done.variant);
                    break;
                }
                left -= taken.getCount();
            }
        }
    }
}
