package industrialnexus.extremereactors.machine;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/** Lets the outside only put things in, or only take things out. */
public final class PortAccess {
    private PortAccess() {
    }

    public record Fluids(IFluidHandler inner, boolean canInsert, boolean canExtract) implements IFluidHandler {
        @Override
        public int getTanks() {
            return inner.getTanks();
        }

        @Override
        public FluidStack getFluidInTank(int tank) {
            return inner.getFluidInTank(tank);
        }

        @Override
        public int getTankCapacity(int tank) {
            return inner.getTankCapacity(tank);
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            return canInsert && inner.isFluidValid(tank, stack);
        }

        @Override
        public int fill(FluidStack stack, FluidAction action) {
            return canInsert ? inner.fill(stack, action) : 0;
        }

        @Override
        public FluidStack drain(FluidStack stack, FluidAction action) {
            return canExtract ? inner.drain(stack, action) : FluidStack.EMPTY;
        }

        @Override
        public FluidStack drain(int amount, FluidAction action) {
            return canExtract ? inner.drain(amount, action) : FluidStack.EMPTY;
        }
    }

    /** Some of the slots, where {@code out} is the first one that things can be taken from and all before it take things in. */
    public record Slots(IItemHandler inner, int start, int size, int out) implements IItemHandler {
        @Override
        public int getSlots() {
            return size;
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return inner.getStackInSlot(start + slot);
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return start + slot < out ? inner.insertItem(start + slot, stack, simulate) : stack;
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return start + slot >= out ? inner.extractItem(start + slot, amount, simulate) : ItemStack.EMPTY;
        }

        @Override
        public int getSlotLimit(int slot) {
            return inner.getSlotLimit(start + slot);
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return start + slot < out && inner.isItemValid(start + slot, stack);
        }

        /** Moves as much as possible of one slot into something else. */
        public void push(int slot, IItemHandler target) {
            ItemStack offered = extractItem(slot, 64, true);
            if (!offered.isEmpty()) {
                int moved = offered.getCount() - ItemHandlerHelper.insertItemStacked(target, offered, true).getCount();
                if (moved > 0) {
                    ItemHandlerHelper.insertItemStacked(target, extractItem(slot, moved, false), false);
                }
            }
        }
    }
}
