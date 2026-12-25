// Written for Industrial Nexus (2026-12).
package industrialnexus.transfer.old;

import com.google.common.collect.MapMaker;
import industrialnexus.transfer.ResourceHandler;
import industrialnexus.transfer.energy.EnergyHandler;
import industrialnexus.transfer.fluid.FluidResource;
import industrialnexus.transfer.item.ItemResource;
import industrialnexus.transfer.transaction.SnapshotJournal;
import industrialnexus.transfer.transaction.TransactionContext;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;
import java.util.function.IntUnaryOperator;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.IItemHandler;

/**
 * The storages of other mods, for the bundled ones.
 * <p>
 * NeoForge's older storages cannot take back what they did, so nothing is done to them before the outermost transaction is committed.
 * Until then the amounts are kept here, and the storage is asked whether it would accept everything together. What
 * cannot be asked that way, such as taking out of a slot into which something was just put, is refused.
 */
abstract class Foreign<K> extends SnapshotJournal<Map<K, Foreign.Change>> {
    private static final Map<Object, Foreign<?>> KNOWN = new MapMaker().weakValues().makeMap();

    /** An amount that will be put in, or taken out if it is negative. */
    record Change(Object resource, int amount) {}

    protected Map<K, Change> changes = new HashMap<>();

    /** Everyone who uses a storage during a transaction has to use the same object. NeoForge makes a new view of a vanilla container for every question, but these are equal. */
    static <H, F extends Foreign<?>> Foreign<?> of(H handler, Function<H, F> factory) { return KNOWN.computeIfAbsent(handler, h -> factory.apply(handler)); }

    @Override
    protected Map<K, Change> createSnapshot() { return new HashMap<>(changes); }

    @Override
    protected void revertToSnapshot(Map<K, Change> snapshot) { changes = snapshot; }

    @Override
    protected void onRootCommit(Map<K, Change> original) {
        Map<K, Change> work = changes;
        changes = new HashMap<>();
        // Taking out first makes room.
        work.forEach((key, change) -> { if (change.amount < 0) carryOut(key, change); });
        work.forEach((key, change) -> { if (change.amount > 0) carryOut(key, change); });
    }

    protected abstract void carryOut(K key, Change change);

    protected int pending(K key) { return changes.containsKey(key) ? changes.get(key).amount : 0; }

    /** @param total what the storage would move of an amount in all */
    protected int move(K key, Object resource, int amount, int sign, TransactionContext transaction, IntUnaryOperator total) {
        Change before = changes.get(key);
        if (amount <= 0 || before != null && (!before.resource.equals(resource) || before.amount * sign < 0)) return 0;
        int already = before == null ? 0 : Math.abs(before.amount);
        int moved = Math.min(amount, total.applyAsInt((int) Math.min(Integer.MAX_VALUE, (long) already + amount)) - already);
        if (moved <= 0) return 0;
        updateSnapshots(transaction);
        changes.put(key, new Change(resource, sign * (already + moved)));
        return moved;
    }

    static final class Items extends Foreign<Integer> implements ResourceHandler<ItemResource> {
        private final IItemHandler handler;

        Items(IItemHandler handler) { this.handler = handler; }

        @Override
        public int size() { return handler.getSlots(); }

        @Override
        public ItemResource getResource(int index) {
            Change change = changes.get(index);
            ItemStack stack = handler.getStackInSlot(index);
            if (change != null && change.amount > 0) return (ItemResource) change.resource;
            return stack.getCount() + pending(index) <= 0 ? ItemResource.EMPTY : ItemResource.of(stack);
        }

        @Override
        public long getAmountAsLong(int index) { return Math.max(0, handler.getStackInSlot(index).getCount() + pending(index)); }

        @Override
        public long getCapacityAsLong(int index, ItemResource resource) { return resource.isEmpty() ? handler.getSlotLimit(index) : Math.min(handler.getSlotLimit(index), resource.getMaxStackSize()); }

        @Override
        public boolean isValid(int index, ItemResource resource) { return handler.isItemValid(index, resource.toStack()); }

        @Override
        public int insert(int index, ItemResource resource, int amount, TransactionContext transaction) {
            return move(index, resource, amount, 1, transaction, all -> all - handler.insertItem(index, resource.toStack(all), true).getCount());
        }

        @Override
        public int extract(int index, ItemResource resource, int amount, TransactionContext transaction) {
            return move(index, resource, amount, -1, transaction, all -> {
                ItemStack taken = handler.extractItem(index, all, true);
                return resource.matches(taken) ? taken.getCount() : 0;
            });
        }

        @Override
        protected void carryOut(Integer index, Change change) {
            if (change.amount > 0) handler.insertItem(index, ((ItemResource) change.resource).toStack(change.amount), false);
            else handler.extractItem(index, -change.amount, false);
        }
    }

    /** NeoForge's older tanks take what they are given without being told where to put it, so the changes are kept for each fluid. */
    static final class Fluids extends Foreign<FluidResource> implements ResourceHandler<FluidResource> {
        private final IFluidHandler handler;

        Fluids(IFluidHandler handler) { this.handler = handler; }

        @Override
        public int size() { return handler.getTanks(); }

        @Override
        public FluidResource getResource(int index) { return getAmountAsLong(index) <= 0 ? FluidResource.EMPTY : Kind.toNew(handler.getFluidInTank(index)); }

        @Override
        public long getAmountAsLong(int index) {
            var stack = handler.getFluidInTank(index);
            return Math.max(0, stack.getAmount() + Math.min(0, pending(Kind.toNew(stack))));
        }

        @Override
        public long getCapacityAsLong(int index, FluidResource resource) { return handler.getTankCapacity(index); }

        @Override
        public boolean isValid(int index, FluidResource resource) { return Kind.isPlain(resource) && handler.isFluidValid(index, Kind.toOld(resource, 1)); }

        @Override
        public int insert(int index, FluidResource resource, int amount, TransactionContext transaction) { return insert(resource, amount, transaction); }

        @Override
        public int extract(int index, FluidResource resource, int amount, TransactionContext transaction) { return getResource(index).equals(resource) ? extract(resource, amount, transaction) : 0; }

        /** Two fluids at once could both be promised the same empty tank. */
        private boolean isBusy(FluidResource resource) { return !changes.isEmpty() && !changes.containsKey(resource); }

        @Override
        public int insert(FluidResource resource, int amount, TransactionContext transaction) {
            return !Kind.isPlain(resource) || isBusy(resource) ? 0 : move(resource, resource, amount, 1, transaction, all -> handler.fill(Kind.toOld(resource, all), IFluidHandler.FluidAction.SIMULATE));
        }

        @Override
        public int extract(FluidResource resource, int amount, TransactionContext transaction) {
            return !Kind.isPlain(resource) || isBusy(resource) ? 0 : move(resource, resource, amount, -1, transaction, all -> handler.drain(Kind.toOld(resource, all), IFluidHandler.FluidAction.SIMULATE).getAmount());
        }

        @Override
        protected void carryOut(FluidResource fluid, Change change) {
            if (change.amount > 0) handler.fill(Kind.toOld(fluid, change.amount), IFluidHandler.FluidAction.EXECUTE);
            else handler.drain(Kind.toOld(fluid, -change.amount), IFluidHandler.FluidAction.EXECUTE);
        }
    }

    static final class Energy extends Foreign<Boolean> implements EnergyHandler {
        private final IEnergyStorage storage;

        Energy(IEnergyStorage storage) { this.storage = storage; }

        @Override
        public long getAmountAsLong() { return Math.max(0, (long) storage.getEnergyStored() + pending(true)); }

        @Override
        public long getCapacityAsLong() { return storage.getMaxEnergyStored(); }

        @Override
        public int insert(int amount, TransactionContext transaction) { return !storage.canReceive() ? 0 : move(true, "energy", amount, 1, transaction, all -> storage.receiveEnergy(all, true)); }

        @Override
        public int extract(int amount, TransactionContext transaction) { return !storage.canExtract() ? 0 : move(true, "energy", amount, -1, transaction, all -> storage.extractEnergy(all, true)); }

        @Override
        protected void carryOut(Boolean key, Change change) {
            if (change.amount > 0) storage.receiveEnergy(change.amount, false);
            else storage.extractEnergy(-change.amount, false);
        }
    }
}
