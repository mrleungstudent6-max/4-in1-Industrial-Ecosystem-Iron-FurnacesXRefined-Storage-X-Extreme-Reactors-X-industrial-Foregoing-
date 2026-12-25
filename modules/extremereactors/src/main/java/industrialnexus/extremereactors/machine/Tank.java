package industrialnexus.extremereactors.machine;

import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.fluid.FluidStacksResourceHandler;

import java.util.function.Predicate;

/** A single fluid tank with a filter. */
public class Tank extends FluidStacksResourceHandler {
    private final Predicate<Fluid> filter;

    public Tank(int capacity, Predicate<Fluid> filter) {
        super(1, capacity);
        this.filter = filter;
    }

    @Override
    public boolean isValid(int index, FluidResource resource) {
        return filter.test(resource.getFluid());
    }

    @Override
    public void deserialize(ValueInput input) {
        // Content that no longer exists (its mod was removed) becomes an empty slot. A shorter list would make the machine crash.
        input.read("stacks", FluidStack.OPTIONAL_CODEC.orElse(FluidStack.EMPTY).listOf()).ifPresent(loaded -> {
            NonNullList<FluidStack> all = NonNullList.withSize(Math.max(size(), loaded.size()), FluidStack.EMPTY);
            for (int i = 0; i < loaded.size(); i++) all.set(i, loaded.get(i));
            setStacks(all);
        });
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
        if (amount() > capacity) {
            setAmount(capacity);
        }
    }

    public int capacity() {
        return capacity;
    }

    public int amount() {
        return getAmountAsInt(0);
    }

    public int space() {
        return Math.max(0, capacity - amount());
    }

    public Fluid fluid() {
        return getResource(0).getFluid();
    }

    public void setAmount(int amount) {
        set(0, amount <= 0 ? FluidResource.EMPTY : getResource(0), Math.max(0, amount));
    }

    /** Adds fluid made by the machine itself. */
    public void produce(Fluid fluid, int amount) {
        if (amount > 0) {
            FluidResource resource = amount() > 0 ? getResource(0) : FluidResource.of(fluid);
            set(0, resource, Math.min(capacity, amount() + amount));
        }
    }

    public void clear() {
        set(0, FluidResource.EMPTY, 0);
    }

    public void gui(CompoundTag tag, String key) {
        CompoundTag tank = new CompoundTag();
        FluidStack stack = getResource(0).toStack(1);
        tank.putInt("amount", amount());
        tank.putInt("capacity", capacity);
        if (amount() > 0) {
            tank.putString("fluid", net.minecraft.core.registries.BuiltInRegistries.FLUID.getKey(stack.getFluid()).toString());
        }
        tag.put(key, tank);
    }
}
