package industrialnexus.neo.fabric;

import industrialnexus.neo.neoforge.energy.IEnergyStorage;
import java.util.function.Function;
import net.fabricmc.fabric.api.transfer.v1.context.ContainerItemContext;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import net.fabricmc.fabric.api.transfer.v1.transaction.base.SnapshotParticipant;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import team.reborn.energy.api.EnergyStorage;

/** One FE of the bundled mods is one unit of Tech Reborn Energy, the energy that most Fabric mods use. */
final class Energy {
    private static final Transactions.Shared<IEnergyStorage, Exposed> SHARED = new Transactions.Shared<>(Exposed::new);
    private Energy() {}

    static EnergyStorage expose(IEnergyStorage storage) { return storage instanceof Foreign foreign ? foreign.storage : SHARED.get(storage); }

    record Foreign(EnergyStorage storage) implements IEnergyStorage {
        @Override
        public int receiveEnergy(int max, boolean simulate) { return canReceive() ? Transactions.move(max, 1, simulate, storage::insert) : 0; }
        @Override
        public int extractEnergy(int max, boolean simulate) { return canExtract() ? Transactions.move(max, 1, simulate, storage::extract) : 0; }
        @Override
        public int getEnergyStored() { return (int) Math.min(Integer.MAX_VALUE, storage.getAmount()); }
        @Override
        public int getMaxEnergyStored() { return (int) Math.min(Integer.MAX_VALUE, storage.getCapacity()); }
        @Override
        public boolean canExtract() { return storage.supportsExtraction(); }
        @Override
        public boolean canReceive() { return storage.supportsInsertion(); }
    }

    static @Nullable IEnergyStorage ofItem(ItemStack stack) {
        EnergyStorage storage = ContainerItemContext.ofSingleSlot(new ItemSlot(stack)).find(EnergyStorage.ITEM);
        return storage == null ? null : new Foreign(storage);
    }

    private static int whole(long amount) { return (int) Math.min(1 << 30, amount); }

    /** What a transaction does is only tried at first and done when the transaction is sure to stay. */
    private static final class Exposed extends SnapshotParticipant<Integer> implements EnergyStorage {
        private final IEnergyStorage storage;
        private int pending;
        private Exposed(IEnergyStorage storage) { this.storage = storage; }

        private long change(int by, TransactionContext transaction) {
            if (by == 0) return 0;
            updateSnapshots(transaction);
            pending += by;
            return Math.abs(by);
        }

        @Override
        public boolean supportsInsertion() { return storage.canReceive(); }
        @Override
        public boolean supportsExtraction() { return storage.canExtract(); }
        @Override
        public long insert(long max, TransactionContext transaction) {
            if (max <= 0) return 0;
            return change(pending < 0 ? Math.min(whole(max), -pending) : Math.max(0, storage.receiveEnergy(whole(max + pending), true) - pending), transaction);
        }
        @Override
        public long extract(long max, TransactionContext transaction) {
            if (max <= 0) return 0;
            return change(-(pending > 0 ? Math.min(whole(max), pending) : Math.max(0, storage.extractEnergy(whole(max - pending), true) + pending)), transaction);
        }
        @Override
        public long getAmount() { return (long) storage.getEnergyStored() + pending; }
        @Override
        public long getCapacity() { return storage.getMaxEnergyStored(); }
        @Override
        protected Integer createSnapshot() { return pending; }
        @Override
        protected void readSnapshot(Integer snapshot) { pending = snapshot; }
        @Override
        protected void onFinalCommit() {
            int done = pending;
            pending = 0;
            if (done > 0) storage.receiveEnergy(done, false);
            else if (done < 0) storage.extractEnergy(-done, false);
        }
    }

    /** An item of a bundled mod, for other mods. A copy is changed and takes the place of the item. */
    record ExposedItem(ContainerItemContext context, Function<ItemStack, @Nullable IEnergyStorage> finder) implements EnergyStorage {
        private interface Move { int run(IEnergyStorage storage); }

        private long move(Move move, TransactionContext transaction) {
            if (context.getItemVariant().isBlank()) return 0;
            ItemStack stack = context.getItemVariant().toStack();
            IEnergyStorage storage = finder.apply(stack);
            int moved = storage == null ? 0 : move.run(storage);
            return moved > 0 && context.exchange(ItemVariant.of(stack), 1, transaction) == 1 ? moved : 0;
        }

        private @Nullable IEnergyStorage storage() { return context.getItemVariant().isBlank() ? null : finder.apply(context.getItemVariant().toStack()); }

        @Override
        public long insert(long max, TransactionContext transaction) { return move(s -> s.receiveEnergy(whole(max), false), transaction); }
        @Override
        public long extract(long max, TransactionContext transaction) { return move(s -> s.extractEnergy(whole(max), false), transaction); }
        @Override
        public boolean supportsInsertion() { return storage() instanceof IEnergyStorage s && s.canReceive(); }
        @Override
        public boolean supportsExtraction() { return storage() instanceof IEnergyStorage s && s.canExtract(); }
        @Override
        public long getAmount() { return storage() instanceof IEnergyStorage s ? s.getEnergyStored() : 0; }
        @Override
        public long getCapacity() { return storage() instanceof IEnergyStorage s ? s.getMaxEnergyStored() : 0; }
    }
}
