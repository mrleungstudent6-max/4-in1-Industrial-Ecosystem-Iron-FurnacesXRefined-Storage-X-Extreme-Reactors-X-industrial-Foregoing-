package industrialnexus.extremereactors.entity;

import industrialnexus.extremereactors.machine.Items;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;
import net.minecraft.core.HolderLookup;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.IItemHandler;
import industrialnexus.extremereactors.PartType;
import industrialnexus.extremereactors.Reactant;
import industrialnexus.extremereactors.machine.PortAccess;
import industrialnexus.extremereactors.machine.Reactor;
import industrialnexus.extremereactors.machine.Tank;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.capabilities.BlockCapabilityCache;
import net.neoforged.neoforge.capabilities.Capabilities;
import org.jetbrains.annotations.Nullable;

/** Brings fuel into a reactor in inlet mode and waste out of it in outlet mode. */
public abstract class AccessPortEntity extends PartEntity {
    protected static final int IN = 0;
    protected static final int OUT = 1;

    protected AccessPortEntity(BlockPos pos, BlockState state) {
        super(pos, state);
    }

    protected @Nullable Reactor reactor() {
        return machine() instanceof Reactor reactor ? reactor : null;
    }

    /** The fuel that waits here, or null. */
    public abstract @Nullable Reactant fuel();

    /** @return how much of the fuel waiting here went away, up to {@code max} mB */
    public abstract int takeFuel(int max);

    /** Puts a reactant into the output of this port. @return how much fitted */
    public abstract int give(Reactant reactant, int amount);

    @Override
    public boolean hasMenu() {
        return true;
    }

    @Override
    public void action(ServerPlayer player, String action, int value, String text) {
        super.action(player, action, value, text);
        Reactor reactor = reactor();
        if (reactor != null && action.equals("eject_fuel")) {
            reactor.eject(true, this, value != 0);
        } else if (reactor != null && action.equals("eject_waste")) {
            reactor.eject(false, this, value != 0);
        }
    }

    public static class Solid extends AccessPortEntity {
        private final Items items = new Items(2) {
            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                return slot == IN && Reactant.of(stack.getItem(), true) != null;
            }

            @Override
            protected void onContentsChanged(int slot) {
                save();
            }
        };
        private @Nullable BlockCapabilityCache<IItemHandler, Direction> outside;

        public Solid(BlockPos pos, BlockState state) {
            super(pos, state);
        }

        @Override
        public Items items() {
            return items;
        }

        @Override
        public int[] slotPositions() {
            return new int[]{62, 42, 146, 42};
        }

        @Override
        public PortAccess.Slots itemHandler() {
            return isOutput() ? new PortAccess.Slots(items, OUT, 1, OUT) : new PortAccess.Slots(items, IN, 1, OUT);
        }

        @Override
        public @Nullable Reactant fuel() {
            return items.count(IN) == 0 ? null : Reactant.of(items.getStackInSlot(IN).getItem(), true);
        }

        @Override
        public int takeFuel(int max) {
            Reactant fuel = fuel();
            int each = fuel == null ? 0 : fuel.amountIn(items.getStackInSlot(IN).getItem());
            int count = each == 0 ? 0 : Math.min(max / each, items.count(IN));
            if (count > 0) {
                items.setCount(IN, items.count(IN) - count);
            }
            return count * each;
        }

        @Override
        public int give(Reactant reactant, int amount) {
            ItemStack now = items.getStackInSlot(OUT);
            Item item = now.isEmpty() ? BuiltInRegistries.ITEM.get(industrialnexus.extremereactors.ExtremeReactors.id(reactant.id + "_ingot")) : now.getItem();
            int each = reactant.amountIn(item);
            if (each == 0) {
                return 0;
            }
            int before = items.count(OUT);
            int count = Math.min(amount / each, item.getDefaultMaxStackSize() - before);
            if (count > 0) {
                items.setStackInSlot(OUT, new ItemStack(item, before + count));
            }
            return Math.max(0, count) * each;
        }

        @Override
        public void assembled() {
            outside = BlockCapabilityCache.create(Capabilities.ItemHandler.BLOCK, server(), worldPosition.relative(facing()), facing().getOpposite());
            showLinked(outside.getCapability() != null);
        }

        @Override
        public void detach() {
            super.detach();
            outside = null;
        }

        @Override
        public void serverTick() {
            if (outside == null || machine().age() % 10 != 0) {
                return;
            }
            IItemHandler other = outside.getCapability();
            showLinked(other != null);
            if (other != null && isOutput() && items.count(OUT) > 0) {
                itemHandler().push(0, other);
            }
        }

        @Override
        protected void saveAdditional(CompoundTag output, HolderLookup.Provider registries) {
            super.saveAdditional(output, registries);
            output.put("items", items.serializeNBT(registries));
        }

        @Override
        protected void loadAdditional(CompoundTag input, HolderLookup.Provider registries) {
            super.loadAdditional(input, registries);
            items.deserializeNBT(registries, input.getCompound("items"));
        }
    }

    public static class Liquid extends AccessPortEntity {
        private static final int CAPACITY = 8000;
        private final Tank fuelTank = tank(true);
        private final Tank wasteTank = tank(false);
        private @Nullable BlockCapabilityCache<IFluidHandler, Direction> outside;

        public Liquid(BlockPos pos, BlockState state) {
            super(pos, state);
        }

        private Tank tank(boolean fuel) {
            return new Tank(CAPACITY, fluid -> Reactant.of(fluid, true) != null || !fuel && Reactant.of(fluid, false) != null) {
                @Override
                protected void onContentsChanged() {
                    save();
                }
            };
        }

        @Override
        public IFluidHandler fluidHandler() {
            return new PortAccess.Fluids(isOutput() ? wasteTank : fuelTank, !isOutput(), isOutput());
        }

        @Override
        public @Nullable Reactant fuel() {
            return fuelTank.amount() == 0 ? null : Reactant.of(fuelTank.fluid(), true);
        }

        @Override
        public int takeFuel(int max) {
            int amount = Math.min(max, fuelTank.amount());
            fuelTank.setAmount(fuelTank.amount() - amount);
            return amount;
        }

        @Override
        public int give(Reactant reactant, int amount) {
            if (wasteTank.amount() > 0 && !wasteTank.fluid().builtInRegistryHolder().is(reactant.fluid)) {
                return 0;
            }
            int given = Math.min(amount, wasteTank.space());
            Fluid fluid = BuiltInRegistries.FLUID.get(industrialnexus.extremereactors.ExtremeReactors.id(reactant.id));
            wasteTank.produce(fluid, given);
            return given;
        }

        @Override
        public void assembled() {
            outside = BlockCapabilityCache.create(Capabilities.FluidHandler.BLOCK, server(), worldPosition.relative(facing()), facing().getOpposite());
            showLinked(outside.getCapability() != null);
        }

        @Override
        public void detach() {
            super.detach();
            outside = null;
        }

        @Override
        public void serverTick() {
            if (outside == null || machine().age() % 10 != 0) {
                return;
            }
            IFluidHandler other = outside.getCapability();
            showLinked(other != null);
            if (other != null && isOutput() && wasteTank.amount() > 0) {
                net.neoforged.neoforge.fluids.FluidUtil.tryFluidTransfer(other, wasteTank, CAPACITY, true);
            }
        }

        @Override
        public void gui(CompoundTag tag) {
            super.gui(tag);
            fuelTank.gui(tag, "fuel_tank");
            wasteTank.gui(tag, "waste_tank");
        }

        @Override
        protected void saveAdditional(CompoundTag output, HolderLookup.Provider registries) {
            super.saveAdditional(output, registries);
            output.put("fuel", fuelTank.serializeNBT(registries));
            output.put("waste", wasteTank.serializeNBT(registries));
        }

        @Override
        protected void loadAdditional(CompoundTag input, HolderLookup.Provider registries) {
            super.loadAdditional(input, registries);
            fuelTank.deserializeNBT(registries, input.getCompound("fuel"));
            wasteTank.deserializeNBT(registries, input.getCompound("waste"));
        }
    }

    @Override
    public PartType type() {
        return part.type();
    }
}
