package industrialnexus.extremereactors.machine;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

import java.util.function.Predicate;

/** A single fluid tank with a filter. */
public class Tank extends FluidTank {
    public Tank(int capacity, Predicate<Fluid> filter) {
        super(capacity, stack -> filter.test(stack.getFluid()));
    }

    @Override
    public Tank setCapacity(int capacity) {
        super.setCapacity(capacity);
        if (amount() > capacity) {
            setAmount(capacity);
        }
        return this;
    }

    public int capacity() {
        return capacity;
    }

    public int amount() {
        return getFluidAmount();
    }

    public int space() {
        return Math.max(0, capacity - amount());
    }

    public Fluid fluid() {
        return getFluid().getFluid();
    }

    private void set(FluidStack stack) {
        setFluid(stack);
        onContentsChanged();
    }

    public void setAmount(int amount) {
        set(amount <= 0 ? FluidStack.EMPTY : getFluid().copyWithAmount(amount));
    }

    /** Adds fluid made by the machine itself. */
    public void produce(Fluid fluid, int amount) {
        if (amount > 0) {
            int total = Math.min(capacity, amount() + amount);
            set(amount() > 0 ? getFluid().copyWithAmount(total) : new FluidStack(fluid, total));
        }
    }

    public void clear() {
        set(FluidStack.EMPTY);
    }

    public CompoundTag serializeNBT(HolderLookup.Provider registries) {
        return writeToNBT(registries, new CompoundTag());
    }

    public void deserializeNBT(HolderLookup.Provider registries, CompoundTag tag) {
        readFromNBT(registries, tag);
    }

    public void gui(CompoundTag tag, String key) {
        CompoundTag tank = new CompoundTag();
        tank.putInt("amount", amount());
        tank.putInt("capacity", capacity);
        if (amount() > 0) {
            tank.putString("fluid", BuiltInRegistries.FLUID.getKey(fluid()).toString());
        }
        tag.put(key, tank);
    }
}
