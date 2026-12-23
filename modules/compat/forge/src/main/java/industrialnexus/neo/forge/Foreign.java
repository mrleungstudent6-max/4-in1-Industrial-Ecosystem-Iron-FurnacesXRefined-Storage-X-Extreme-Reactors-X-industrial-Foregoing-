package industrialnexus.neo.forge;

import industrialnexus.neo.neoforge.energy.IEnergyStorage;
import industrialnexus.neo.neoforge.fluids.FluidStack;
import industrialnexus.neo.neoforge.fluids.capability.IFluidHandler;
import industrialnexus.neo.neoforge.fluids.capability.IFluidHandlerItem;
import industrialnexus.neo.neoforge.items.IItemHandler;
import net.minecraft.world.item.ItemStack;

/** The storages of other mods, for the bundled ones. */
final class Foreign {
    private Foreign() {}

    record Items(net.minecraftforge.items.IItemHandler handler) implements IItemHandler {
        @Override
        public int getSlots() { return handler.getSlots(); }

        @Override
        public ItemStack getStackInSlot(int slot) { return handler.getStackInSlot(slot); }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) { return handler.insertItem(slot, stack, simulate); }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) { return handler.extractItem(slot, amount, simulate); }

        @Override
        public int getSlotLimit(int slot) { return handler.getSlotLimit(slot); }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) { return handler.isItemValid(slot, stack); }
    }

    static class Fluids implements IFluidHandler {
        private final net.minecraftforge.fluids.capability.IFluidHandler handler;

        Fluids(net.minecraftforge.fluids.capability.IFluidHandler handler) { this.handler = handler; }

        @Override
        public int getTanks() { return handler.getTanks(); }

        @Override
        public FluidStack getFluidInTank(int tank) { return Kind.toNeo(handler.getFluidInTank(tank)); }

        @Override
        public int getTankCapacity(int tank) { return handler.getTankCapacity(tank); }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            var fluid = Kind.toForge(stack);
            return !fluid.isEmpty() && handler.isFluidValid(tank, fluid);
        }

        @Override
        public int fill(FluidStack stack, FluidAction action) {
            var fluid = Kind.toForge(stack);
            return fluid.isEmpty() ? 0 : handler.fill(fluid, Kind.toForge(action));
        }

        @Override
        public FluidStack drain(FluidStack stack, FluidAction action) {
            var fluid = Kind.toForge(stack);
            return fluid.isEmpty() ? FluidStack.EMPTY : Kind.toNeo(handler.drain(fluid, Kind.toForge(action)));
        }

        /** Tried first: a fluid that cannot cross must not be lost. */
        @Override
        public FluidStack drain(int amount, FluidAction action) {
            FluidStack found = Kind.toNeo(handler.drain(amount, Kind.toForge(FluidAction.SIMULATE)));
            return found.isEmpty() || action.simulate() ? found : drain(found, action);
        }
    }

    static final class FluidItem extends Fluids implements IFluidHandlerItem {
        private final net.minecraftforge.fluids.capability.IFluidHandlerItem handler;

        FluidItem(net.minecraftforge.fluids.capability.IFluidHandlerItem handler) {
            super(handler);
            this.handler = handler;
        }

        @Override
        public ItemStack getContainer() { return handler.getContainer(); }
    }

    record Energy(net.minecraftforge.energy.IEnergyStorage storage) implements IEnergyStorage {
        @Override
        public int receiveEnergy(int amount, boolean simulate) { return storage.receiveEnergy(amount, simulate); }

        @Override
        public int extractEnergy(int amount, boolean simulate) { return storage.extractEnergy(amount, simulate); }

        @Override
        public int getEnergyStored() { return storage.getEnergyStored(); }

        @Override
        public int getMaxEnergyStored() { return storage.getMaxEnergyStored(); }

        @Override
        public boolean canExtract() { return storage.canExtract(); }

        @Override
        public boolean canReceive() { return storage.canReceive(); }
    }
}
