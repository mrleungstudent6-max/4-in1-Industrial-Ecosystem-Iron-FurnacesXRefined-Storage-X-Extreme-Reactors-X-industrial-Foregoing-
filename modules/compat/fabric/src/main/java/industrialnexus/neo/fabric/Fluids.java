package industrialnexus.neo.fabric;

import industrialnexus.neo.neoforge.fluids.FluidStack;
import industrialnexus.neo.neoforge.fluids.capability.IFluidHandler;
import industrialnexus.neo.neoforge.fluids.capability.IFluidHandlerItem;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.function.Function;
import net.fabricmc.fabric.api.transfer.v1.context.ContainerItemContext;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageView;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import net.fabricmc.fabric.api.transfer.v1.transaction.base.SnapshotParticipant;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/** Fluids on both sides. Fabric counts them in 1/81000 of a bucket. */
final class Fluids {
    static final int UNIT = 81;
    private static final Transactions.Shared<IFluidHandler, Exposed> SHARED = new Transactions.Shared<>(Exposed::new);
    private Fluids() {}

    static FluidVariant variant(FluidStack stack) { return stack.isEmpty() ? FluidVariant.blank() : FluidVariant.of(stack.getFluid(), stack.getComponentsPatch()); }
    static FluidStack stack(FluidVariant variant, long millibuckets) {
        return variant.isBlank() || millibuckets <= 0 ? FluidStack.EMPTY : new FluidStack(variant.getFluid().builtInRegistryHolder(), (int) Math.min(Integer.MAX_VALUE, millibuckets), variant.getComponents());
    }

    static Storage<FluidVariant> expose(IFluidHandler handler) { return handler instanceof Foreign foreign ? foreign.storage() : SHARED.get(handler); }

    /** The tank of another mod, for the bundled mods. */
    static class Foreign implements IFluidHandler {
        private final Storage<FluidVariant> storage;
        Foreign(Storage<FluidVariant> storage) { this.storage = storage; }
        Storage<FluidVariant> storage() { return storage; }

        private List<StorageView<FluidVariant>> views() {
            List<StorageView<FluidVariant>> views = new ArrayList<>();
            storage().forEach(views::add);
            return views;
        }

        @Override
        public int getTanks() { return Math.max(1, views().size()); }

        @Override
        public FluidStack getFluidInTank(int tank) {
            var views = views();
            return tank < views.size() ? stack(views.get(tank).getResource(), views.get(tank).getAmount() / UNIT) : FluidStack.EMPTY;
        }

        @Override
        public int getTankCapacity(int tank) {
            var views = views();
            return tank < views.size() ? (int) Math.min(Integer.MAX_VALUE, views.get(tank).getCapacity() / UNIT) : 0;
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) { return storage().supportsInsertion(); }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            FluidVariant variant = variant(resource);
            return variant.isBlank() ? 0 : Transactions.move(resource.getAmount(), UNIT, action.simulate(), (max, tx) -> storage().insert(variant, max, tx));
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            FluidVariant variant = variant(resource);
            return variant.isBlank() ? FluidStack.EMPTY : stack(variant, Transactions.move(resource.getAmount(), UNIT, action.simulate(), (max, tx) -> storage().extract(variant, max, tx)));
        }

        @Override
        public FluidStack drain(int max, FluidAction action) {
            for (var view : views()) if (!view.isResourceBlank()) {
                FluidStack drained = drain(stack(view.getResource(), max), action);
                if (!drained.isEmpty()) return drained;
            }
            return FluidStack.EMPTY;
        }
    }

    /** A container item of another mod. */
    static final class ForeignItem extends Foreign implements IFluidHandlerItem {
        private final ItemSlot slot;

        private ForeignItem(ItemSlot slot, Storage<FluidVariant> storage) {
            super(storage);
            this.slot = slot;
        }

        static @Nullable ForeignItem of(ItemStack stack) {
            ItemSlot slot = new ItemSlot(stack);
            Storage<FluidVariant> storage = ContainerItemContext.ofSingleSlot(slot).find(net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage.ITEM);
            return storage == null ? null : new ForeignItem(slot, storage);
        }

        /** The item may have become another one, with another storage. */
        @Override
        Storage<FluidVariant> storage() {
            Storage<FluidVariant> storage = ContainerItemContext.ofSingleSlot(slot).find(net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage.ITEM);
            return storage == null ? Storage.empty() : storage;
        }

        @Override
        public ItemStack getContainer() { return slot.stack(); }
    }

    private record Pending(FluidVariant variant, int change) {
        private static final Pending NONE = new Pending(FluidVariant.blank(), 0);
    }

    /** The tanks of a bundled mod, for other mods. What a transaction does is only tried at first and done when the transaction is sure to stay. */
    private static final class Exposed extends SnapshotParticipant<Pending> implements Storage<FluidVariant> {
        private final IFluidHandler handler;
        private Pending pending = Pending.NONE;
        private Exposed(IFluidHandler handler) { this.handler = handler; }

        private void change(FluidVariant variant, int by, TransactionContext transaction) {
            updateSnapshots(transaction);
            pending = pending.change + by == 0 ? Pending.NONE : new Pending(variant, pending.change + by);
        }

        private static int whole(long amount) { return (int) Math.min(1 << 28, amount / UNIT); }

        @Override
        public long insert(FluidVariant variant, long max, TransactionContext transaction) {
            int amount = whole(max);
            if (variant.isBlank() || amount <= 0 || pending.change != 0 && !pending.variant.equals(variant)) return 0;
            if (pending.change < 0) amount = Math.min(amount, -pending.change);
            else amount = handler.fill(stack(variant, pending.change + amount), IFluidHandler.FluidAction.SIMULATE) - pending.change;
            if (amount <= 0) return 0;
            change(variant, amount, transaction);
            return (long) amount * UNIT;
        }

        @Override
        public long extract(FluidVariant variant, long max, TransactionContext transaction) {
            int amount = whole(max);
            if (variant.isBlank() || amount <= 0 || pending.change != 0 && !pending.variant.equals(variant)) return 0;
            if (pending.change > 0) amount = Math.min(amount, pending.change);
            else {
                FluidStack drained = handler.drain(stack(variant, amount - pending.change), IFluidHandler.FluidAction.SIMULATE);
                if (!variant(drained).equals(variant)) return 0;
                amount = drained.getAmount() + pending.change;
            }
            if (amount <= 0) return 0;
            change(variant, -amount, transaction);
            return (long) amount * UNIT;
        }

        @Override
        public Iterator<StorageView<FluidVariant>> iterator() {
            List<StorageView<FluidVariant>> views = new ArrayList<>();
            for (int i = 0; i < handler.getTanks(); i++) views.add(new Tank(i));
            return views.iterator();
        }

        @Override
        protected Pending createSnapshot() { return pending; }

        @Override
        protected void readSnapshot(Pending snapshot) { pending = snapshot; }

        @Override
        protected void onFinalCommit() {
            Pending done = pending;
            pending = Pending.NONE;
            if (done.change == 0) return;
            FluidStack stack = stack(done.variant, Math.abs(done.change));
            int moved = done.change > 0 ? handler.fill(stack, IFluidHandler.FluidAction.EXECUTE) : handler.drain(stack, IFluidHandler.FluidAction.EXECUTE).getAmount();
            if (moved != stack.getAmount()) FabricMain.LOGGER.warn("{} moved {} mB and not {} mB as it said", handler, moved, stack.getAmount());
        }

        private final class Tank implements StorageView<FluidVariant> {
            private final int tank;
            private Tank(int tank) { this.tank = tank; }
            private FluidStack content() { return handler.getFluidInTank(tank); }
            @Override
            public long extract(FluidVariant variant, long max, TransactionContext transaction) { return variant(content()).equals(variant) ? Exposed.this.extract(variant, max, transaction) : 0; }
            @Override
            public boolean isResourceBlank() { return content().isEmpty(); }
            @Override
            public FluidVariant getResource() { return variant(content()); }
            @Override
            public long getAmount() {
                FluidStack content = content();
                return Math.max(0, content.getAmount() + (pending.change < 0 && variant(content).equals(pending.variant) ? pending.change : 0)) * (long) UNIT;
            }
            @Override
            public long getCapacity() { return (long) handler.getTankCapacity(tank) * UNIT; }
        }
    }

    /** A container item of a bundled mod, for other mods. A copy is changed and takes the place of the item. */
    record ExposedItem(ContainerItemContext context, Function<ItemStack, @Nullable IFluidHandlerItem> finder) implements Storage<FluidVariant> {
        private @Nullable IFluidHandlerItem handler() { return context.getItemVariant().isBlank() ? null : finder.apply(context.getItemVariant().toStack()); }

        private boolean exchange(IFluidHandlerItem handler, TransactionContext transaction) {
            ItemStack container = handler.getContainer();
            if (!container.isEmpty()) return context.exchange(ItemVariant.of(container), 1, transaction) == 1;
            return context.extract(context.getItemVariant(), 1, transaction) == 1;
        }

        @Override
        public long insert(FluidVariant variant, long max, TransactionContext transaction) {
            var handler = handler();
            if (handler == null || variant.isBlank()) return 0;
            int moved = handler.fill(stack(variant, max / UNIT), IFluidHandler.FluidAction.EXECUTE);
            return moved > 0 && exchange(handler, transaction) ? (long) moved * UNIT : 0;
        }

        @Override
        public long extract(FluidVariant variant, long max, TransactionContext transaction) {
            var handler = handler();
            if (handler == null || variant.isBlank()) return 0;
            int moved = handler.drain(stack(variant, max / UNIT), IFluidHandler.FluidAction.EXECUTE).getAmount();
            return moved > 0 && exchange(handler, transaction) ? (long) moved * UNIT : 0;
        }

        @Override
        public Iterator<StorageView<FluidVariant>> iterator() {
            List<StorageView<FluidVariant>> views = new ArrayList<>();
            var handler = handler();
            if (handler != null) for (int i = 0; i < handler.getTanks(); i++) {
                FluidStack content = handler.getFluidInTank(i);
                long capacity = (long) handler.getTankCapacity(i) * UNIT;
                views.add(new View(this, variant(content), (long) content.getAmount() * UNIT, capacity));
            }
            return views.iterator();
        }

        private record View(ExposedItem item, FluidVariant getResource, long getAmount, long getCapacity) implements StorageView<FluidVariant> {
            @Override
            public boolean isResourceBlank() { return getResource.isBlank(); }
            @Override
            public long extract(FluidVariant variant, long max, TransactionContext transaction) { return item.extract(variant, max, transaction); }
        }
    }
}
