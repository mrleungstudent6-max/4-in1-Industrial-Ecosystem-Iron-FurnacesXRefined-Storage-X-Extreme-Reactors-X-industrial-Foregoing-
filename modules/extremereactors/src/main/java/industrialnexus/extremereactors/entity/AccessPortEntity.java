package industrialnexus.extremereactors.entity;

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
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.capabilities.BlockCapabilityCache;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.ResourceHandlerUtil;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;
import org.jspecify.annotations.Nullable;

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
        private final ItemStacksResourceHandler items = new ItemStacksResourceHandler(2) {
            @Override
            public boolean isValid(int index, ItemResource resource) {
                return index == IN && Reactant.of(resource.getItem(), true) != null;
            }

            @Override
            protected void onContentsChanged(int index, net.minecraft.world.item.ItemStack previous) {
                save();
            }
        };
        private @Nullable BlockCapabilityCache<ResourceHandler<ItemResource>, Direction> outside;

        public Solid(BlockPos pos, BlockState state) {
            super(pos, state);
        }

        @Override
        public ItemStacksResourceHandler items() {
            return items;
        }

        @Override
        public int[] slotPositions() {
            return new int[]{62, 42, 146, 42};
        }

        @Override
        public ResourceHandler<ItemResource> itemHandler() {
            return net.neoforged.neoforge.transfer.RangedResourceHandler.of(new PortAccess<>(items, !isOutput(), isOutput()),
                    isOutput() ? OUT : IN, isOutput() ? OUT + 1 : IN + 1);
        }

        @Override
        public @Nullable Reactant fuel() {
            return items.getAmountAsInt(IN) == 0 ? null : Reactant.of(items.getResource(IN).getItem(), true);
        }

        @Override
        public int takeFuel(int max) {
            Reactant fuel = fuel();
            int each = fuel == null ? 0 : fuel.amountIn(items.getResource(IN).getItem());
            int count = each == 0 ? 0 : Math.min(max / each, items.getAmountAsInt(IN));
            if (count > 0) {
                int left = items.getAmountAsInt(IN) - count;
                items.set(IN, left == 0 ? ItemResource.EMPTY : items.getResource(IN), left);
            }
            return count * each;
        }

        @Override
        public int give(Reactant reactant, int amount) {
            ItemResource now = items.getResource(OUT);
            Item item = now.isEmpty() ? BuiltInRegistries.ITEM.getValue(industrialnexus.extremereactors.ExtremeReactors.id(reactant.id + "_ingot")) : now.getItem();
            int each = reactant.amountIn(item);
            if (each == 0) {
                return 0;
            }
            int before = items.getAmountAsInt(OUT);
            int count = Math.min(amount / each, item.getDefaultMaxStackSize() - before);
            if (count > 0) {
                items.set(OUT, ItemResource.of(item), before + count);
            }
            return Math.max(0, count) * each;
        }

        @Override
        public void assembled() {
            outside = BlockCapabilityCache.create(Capabilities.Item.BLOCK, server(), worldPosition.relative(facing()), facing().getOpposite());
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
            ResourceHandler<ItemResource> other = outside.getCapability();
            showLinked(other != null);
            if (other != null && isOutput() && items.getAmountAsInt(OUT) > 0) {
                ResourceHandlerUtil.moveStacking(itemHandler(), other, r -> true, 64, null);
            }
        }

        @Override
        protected void saveAdditional(ValueOutput output) {
            super.saveAdditional(output);
            items.serialize(output.child("items"));
        }

        @Override
        protected void loadAdditional(ValueInput input) {
            super.loadAdditional(input);
            input.child("items").ifPresent(items::deserialize);
        }
    }

    public static class Liquid extends AccessPortEntity {
        private static final int CAPACITY = 8000;
        private final Tank fuelTank = tank(true);
        private final Tank wasteTank = tank(false);
        private @Nullable BlockCapabilityCache<ResourceHandler<FluidResource>, Direction> outside;

        public Liquid(BlockPos pos, BlockState state) {
            super(pos, state);
        }

        private Tank tank(boolean fuel) {
            return new Tank(CAPACITY, fluid -> Reactant.of(fluid, true) != null || !fuel && Reactant.of(fluid, false) != null) {
                @Override
                protected void onContentsChanged(int index, net.neoforged.neoforge.fluids.FluidStack previous) {
                    save();
                }
            };
        }

        @Override
        public ResourceHandler<FluidResource> fluidHandler() {
            return new PortAccess<>(isOutput() ? wasteTank : fuelTank, !isOutput(), isOutput());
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
            Fluid fluid = BuiltInRegistries.FLUID.getValue(industrialnexus.extremereactors.ExtremeReactors.id(reactant.id));
            wasteTank.produce(fluid, given);
            return given;
        }

        @Override
        public void assembled() {
            outside = BlockCapabilityCache.create(Capabilities.Fluid.BLOCK, server(), worldPosition.relative(facing()), facing().getOpposite());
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
            ResourceHandler<FluidResource> other = outside.getCapability();
            showLinked(other != null);
            if (other != null && isOutput() && wasteTank.amount() > 0) {
                ResourceHandlerUtil.move(wasteTank, other, r -> true, CAPACITY, null);
            }
        }

        @Override
        public void gui(CompoundTag tag) {
            super.gui(tag);
            fuelTank.gui(tag, "fuel_tank");
            wasteTank.gui(tag, "waste_tank");
        }

        @Override
        protected void saveAdditional(ValueOutput output) {
            super.saveAdditional(output);
            fuelTank.serialize(output.child("fuel"));
            wasteTank.serialize(output.child("waste"));
        }

        @Override
        protected void loadAdditional(ValueInput input) {
            super.loadAdditional(input);
            input.child("fuel").ifPresent(fuelTank::deserialize);
            input.child("waste").ifPresent(wasteTank::deserialize);
        }
    }

    @Override
    public PartType type() {
        return part.type();
    }
}
