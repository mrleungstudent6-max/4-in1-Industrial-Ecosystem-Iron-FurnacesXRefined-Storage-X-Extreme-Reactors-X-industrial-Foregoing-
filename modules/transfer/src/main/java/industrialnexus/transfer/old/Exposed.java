// Written for Industrial Nexus (2026-12).
package industrialnexus.transfer.old;

import industrialnexus.transfer.Capabilities;
import net.neoforged.neoforge.capabilities.ItemCapability;
import industrialnexus.transfer.ResourceHandler;
import industrialnexus.transfer.access.ItemAccess;
import industrialnexus.transfer.energy.EnergyHandler;
import industrialnexus.transfer.fluid.FluidResource;
import industrialnexus.transfer.item.ItemResource;
import industrialnexus.transfer.transaction.Transaction;
import java.util.HashSet;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.function.Supplier;
import java.util.function.ToIntFunction;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;
import net.neoforged.neoforge.items.IItemHandler;
import org.jspecify.annotations.Nullable;

/** The storages of the bundled mods, for other mods. */
final class Exposed {
    private Exposed() {}

    /** Others ask outside of transactions, but another mod may do so while one of ours is asking it. */
    private static int attempt(boolean simulate, ToIntFunction<Transaction> work) {
        if (Transaction.getLifecycle() == Transaction.Lifecycle.CLOSING) return 0;
        try (Transaction transaction = Transaction.open(Transaction.getCurrentOpenedTransaction())) {
            int moved = work.applyAsInt(transaction);
            if (!simulate && moved > 0) transaction.commit();
            return moved;
        }
    }

    /** The older interface has no place for the item that takes the place of another one, so the stack itself changes. */
    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void write(ItemStack stack, ItemAccess access) {
        if (!access.getResource().is(stack.getItem())) return;
        ItemStack changed = access.getResource().toStack(1);
        Set<DataComponentType<?>> types = new HashSet<>(stack.getComponents().keySet());
        types.addAll(changed.getComponents().keySet());
        for (DataComponentType type : types) stack.set(type, changed.get(type));
    }

    private static <H, T> @Nullable T item(ItemStack stack, ItemCapability<H, ItemAccess> capability, BiFunction<H, ItemAccess, T> view) {
        if (stack.getCount() != 1) return null;
        ItemAccess access = ItemAccess.forStack(stack.copy());
        H handler = stack.getCapability(capability, access);
        return handler == null ? null : view.apply(handler, access);
    }

    static @Nullable IItemHandler items(@Nullable ResourceHandler<ItemResource> handler) { return handler == null ? null : new Items(() -> handler); }

    static @Nullable IFluidHandler fluids(@Nullable ResourceHandler<FluidResource> handler) { return handler == null ? null : new Fluids(() -> handler); }

    static @Nullable IEnergyStorage energy(@Nullable EnergyHandler handler) { return handler == null ? null : new Energy(() -> handler, () -> {}); }

    static @Nullable IItemHandler itemsOf(ItemStack stack) {
        return item(stack, Capabilities.Item.ITEM, (handler, access) -> new Items(() -> handler) {
            @Override
            protected void changed() { write(stack, access); }
        });
    }

    static @Nullable IFluidHandlerItem fluidsOf(ItemStack stack) { return item(stack, Capabilities.Fluid.ITEM, (handler, access) -> new FluidItem(() -> handler, access)); }

    static @Nullable IEnergyStorage energyOf(ItemStack stack) { return item(stack, Capabilities.Energy.ITEM, (handler, access) -> new Energy(() -> handler, () -> write(stack, access))); }

    private static class Items implements IItemHandler {
        private final Supplier<@Nullable ResourceHandler<ItemResource>> handler;

        private Items(Supplier<@Nullable ResourceHandler<ItemResource>> handler) { this.handler = handler; }

        protected void changed() {}

        private boolean has(@Nullable ResourceHandler<ItemResource> h, int slot) { return h != null && slot >= 0 && slot < h.size(); }

        @Override
        public int getSlots() {
            var h = handler.get();
            return h == null ? 0 : h.size();
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            var h = handler.get();
            return !has(h, slot) || h.getResource(slot).isEmpty() ? ItemStack.EMPTY : h.getResource(slot).toStack(h.getAmountAsInt(slot));
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            var h = handler.get();
            if (stack.isEmpty() || !has(h, slot)) return stack;
            int moved = attempt(simulate, t -> h.insert(slot, ItemResource.of(stack), stack.getCount(), t));
            if (moved > 0 && !simulate) changed();
            return moved <= 0 ? stack : moved >= stack.getCount() ? ItemStack.EMPTY : stack.copyWithCount(stack.getCount() - moved);
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            var h = handler.get();
            if (amount <= 0 || !has(h, slot)) return ItemStack.EMPTY;
            ItemResource resource = h.getResource(slot);
            if (resource.isEmpty()) return ItemStack.EMPTY;
            int moved = attempt(simulate, t -> h.extract(slot, resource, Math.min(amount, resource.getMaxStackSize()), t));
            if (moved > 0 && !simulate) changed();
            return moved <= 0 ? ItemStack.EMPTY : resource.toStack(moved);
        }

        @Override
        public int getSlotLimit(int slot) {
            var h = handler.get();
            return has(h, slot) ? h.getCapacityAsInt(slot, h.getResource(slot)) : 0;
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            var h = handler.get();
            return has(h, slot) && !stack.isEmpty() && h.isValid(slot, ItemResource.of(stack));
        }
    }

    private static class Fluids implements IFluidHandler {
        private final Supplier<@Nullable ResourceHandler<FluidResource>> handler;

        private Fluids(Supplier<@Nullable ResourceHandler<FluidResource>> handler) { this.handler = handler; }

        @Override
        public int getTanks() {
            var h = handler.get();
            return h == null ? 0 : h.size();
        }

        @Override
        public FluidStack getFluidInTank(int tank) {
            var h = handler.get();
            return h == null || tank >= h.size() ? FluidStack.EMPTY : Kind.toOld(h.getResource(tank), h.getAmountAsInt(tank));
        }

        @Override
        public int getTankCapacity(int tank) {
            var h = handler.get();
            return h == null || tank >= h.size() ? 0 : h.getCapacityAsInt(tank, h.getResource(tank));
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            var h = handler.get();
            FluidResource fluid = Kind.toNew(stack);
            return h != null && tank < h.size() && !fluid.isEmpty() && h.isValid(tank, fluid);
        }

        @Override
        public int fill(FluidStack stack, FluidAction action) {
            var h = handler.get();
            FluidResource fluid = Kind.toNew(stack);
            return h == null || fluid.isEmpty() ? 0 : attempt(action.simulate(), t -> h.insert(fluid, stack.getAmount(), t));
        }

        @Override
        public FluidStack drain(FluidStack stack, FluidAction action) { return drain(Kind.toNew(stack), stack.getAmount(), action); }

        @Override
        public FluidStack drain(int amount, FluidAction action) {
            var h = handler.get();
            if (h != null) for (int i = 0; i < h.size(); i++) {
                FluidStack drained = drain(h.getResource(i), amount, action);
                if (!drained.isEmpty()) return drained;
            }
            return FluidStack.EMPTY;
        }

        private FluidStack drain(FluidResource fluid, int amount, FluidAction action) {
            var h = handler.get();
            return h == null || !Kind.isPlain(fluid) || amount <= 0 ? FluidStack.EMPTY : Kind.toOld(fluid, attempt(action.simulate(), t -> h.extract(fluid, amount, t)));
        }
    }

    private static final class FluidItem extends Fluids implements IFluidHandlerItem {
        private final ItemAccess access;

        private FluidItem(Supplier<@Nullable ResourceHandler<FluidResource>> handler, ItemAccess access) {
            super(handler);
            this.access = access;
        }

        @Override
        public ItemStack getContainer() { return access.getAmount() <= 0 ? ItemStack.EMPTY : access.getResource().toStack(access.getAmount()); }
    }

    private record Energy(Supplier<@Nullable EnergyHandler> handler, Runnable changed) implements IEnergyStorage {
        private int move(boolean simulate, java.util.function.ToIntBiFunction<EnergyHandler, Transaction> work) {
            var h = handler.get();
            int moved = h == null ? 0 : attempt(simulate, t -> work.applyAsInt(h, t));
            if (moved > 0 && !simulate) changed.run();
            return moved;
        }

        @Override
        public int receiveEnergy(int amount, boolean simulate) { return amount <= 0 ? 0 : move(simulate, (h, t) -> h.insert(amount, t)); }

        @Override
        public int extractEnergy(int amount, boolean simulate) { return amount <= 0 ? 0 : move(simulate, (h, t) -> h.extract(amount, t)); }

        @Override
        public int getEnergyStored() {
            var h = handler.get();
            return h == null ? 0 : h.getAmountAsInt();
        }

        @Override
        public int getMaxEnergyStored() {
            var h = handler.get();
            return h == null ? 0 : h.getCapacityAsInt();
        }

        /** Ours do not say this beforehand, so it is tried. A full storage can still receive later. */
        @Override
        public boolean canExtract() { return getEnergyStored() == 0 || extractEnergy(1, true) > 0; }

        @Override
        public boolean canReceive() { return getEnergyStored() >= getMaxEnergyStored() || receiveEnergy(1, true) > 0; }
    }
}
