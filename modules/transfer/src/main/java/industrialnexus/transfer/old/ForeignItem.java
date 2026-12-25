// Written for Industrial Nexus (2026-12).
package industrialnexus.transfer.old;

import industrialnexus.transfer.ResourceHandler;
import industrialnexus.transfer.access.ItemAccess;
import industrialnexus.transfer.energy.EnergyHandler;
import industrialnexus.transfer.fluid.FluidResource;
import industrialnexus.transfer.item.ItemResource;
import industrialnexus.transfer.transaction.TransactionContext;
import java.util.function.Function;
import java.util.function.ToIntFunction;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.ItemCapability;
import org.jspecify.annotations.Nullable;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;
import net.neoforged.neoforge.items.IItemHandler;

/** What items of other mods hold. Each change is made to a copy of the item, which then takes its place. */
abstract class ForeignItem<H> {
    private final ItemAccess access;
    private final ItemCapability<H, @Nullable Void> capability;

    ForeignItem(ItemAccess access, ItemCapability<H, @Nullable Void> capability) {
        this.access = access;
        this.capability = capability;
    }

    protected ItemStack container(ItemStack copy, H handler) { return copy; }

    protected <R> R ask(R none, Function<H, R> question) {
        H handler = access.getAmount() <= 0 || access.getResource().isEmpty() ? null : access.getResource().toStack(1).getCapability(capability);
        return handler == null ? none : question.apply(handler);
    }

    protected int change(TransactionContext transaction, ToIntFunction<H> work) {
        if (access.getAmount() <= 0 || access.getResource().isEmpty()) return 0;
        ItemStack copy = access.getResource().toStack(1);
        H handler = copy.getCapability(capability);
        int moved = handler == null ? 0 : work.applyAsInt(handler);
        if (moved <= 0) return 0;
        ItemResource result = ItemResource.of(container(copy, handler));
        if (result.isEmpty()) return access.extract(access.getResource(), 1, transaction) == 1 ? moved : 0;
        return access.exchange(result, 1, transaction) == 1 ? moved : 0;
    }

    static final class Energy extends ForeignItem<IEnergyStorage> implements EnergyHandler {
        Energy(ItemAccess access) { super(access, Capabilities.EnergyStorage.ITEM); }

        @Override
        public long getAmountAsLong() { return ask(0, IEnergyStorage::getEnergyStored); }

        @Override
        public long getCapacityAsLong() { return ask(0, IEnergyStorage::getMaxEnergyStored); }

        @Override
        public int insert(int amount, TransactionContext transaction) { return amount <= 0 ? 0 : change(transaction, h -> h.receiveEnergy(amount, false)); }

        @Override
        public int extract(int amount, TransactionContext transaction) { return amount <= 0 ? 0 : change(transaction, h -> h.extractEnergy(amount, false)); }
    }

    static final class Fluids extends ForeignItem<IFluidHandlerItem> implements ResourceHandler<FluidResource> {
        Fluids(ItemAccess access) { super(access, Capabilities.FluidHandler.ITEM); }

        @Override
        protected ItemStack container(ItemStack copy, IFluidHandlerItem handler) { return handler.getContainer(); }

        @Override
        public int size() { return ask(0, IFluidHandler::getTanks); }

        @Override
        public FluidResource getResource(int index) { return ask(FluidResource.EMPTY, h -> index < h.getTanks() ? Kind.toNew(h.getFluidInTank(index)) : FluidResource.EMPTY); }

        @Override
        public long getAmountAsLong(int index) { return ask(0, h -> index < h.getTanks() ? h.getFluidInTank(index).getAmount() : 0); }

        @Override
        public long getCapacityAsLong(int index, FluidResource resource) { return ask(0, h -> index < h.getTanks() ? h.getTankCapacity(index) : 0); }

        @Override
        public boolean isValid(int index, FluidResource resource) { return Kind.isPlain(resource) && ask(false, h -> index < h.getTanks() && h.isFluidValid(index, Kind.toOld(resource, 1))); }

        @Override
        public int insert(int index, FluidResource resource, int amount, TransactionContext transaction) {
            return amount <= 0 || !Kind.isPlain(resource) ? 0 : change(transaction, h -> h.fill(Kind.toOld(resource, amount), IFluidHandler.FluidAction.EXECUTE));
        }

        @Override
        public int extract(int index, FluidResource resource, int amount, TransactionContext transaction) {
            return amount <= 0 || !Kind.isPlain(resource) ? 0 : change(transaction, h -> h.drain(Kind.toOld(resource, amount), IFluidHandler.FluidAction.EXECUTE).getAmount());
        }
    }

    static final class Items extends ForeignItem<IItemHandler> implements ResourceHandler<ItemResource> {
        Items(ItemAccess access) { super(access, Capabilities.ItemHandler.ITEM); }

        @Override
        public int size() { return ask(0, IItemHandler::getSlots); }

        @Override
        public ItemResource getResource(int index) { return ask(ItemResource.EMPTY, h -> ItemResource.of(h.getStackInSlot(index))); }

        @Override
        public long getAmountAsLong(int index) { return ask(0, h -> h.getStackInSlot(index).getCount()); }

        @Override
        public long getCapacityAsLong(int index, ItemResource resource) { return ask(0, h -> h.getSlotLimit(index)); }

        @Override
        public boolean isValid(int index, ItemResource resource) { return ask(false, h -> h.isItemValid(index, resource.toStack())); }

        @Override
        public int insert(int index, ItemResource resource, int amount, TransactionContext transaction) {
            return amount <= 0 ? 0 : change(transaction, h -> amount - h.insertItem(index, resource.toStack(amount), false).getCount());
        }

        @Override
        public int extract(int index, ItemResource resource, int amount, TransactionContext transaction) {
            return amount <= 0 ? 0 : change(transaction, h -> resource.matches(h.getStackInSlot(index)) ? h.extractItem(index, amount, false).getCount() : 0);
        }
    }
}
