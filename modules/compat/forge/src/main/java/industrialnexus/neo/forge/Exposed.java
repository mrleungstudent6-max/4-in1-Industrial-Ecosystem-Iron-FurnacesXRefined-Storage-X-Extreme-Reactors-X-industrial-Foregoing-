package industrialnexus.neo.forge;

import industrialnexus.neo.neoforge.capabilities.BlockCapability;
import industrialnexus.neo.neoforge.capabilities.Capabilities;
import industrialnexus.neo.neoforge.capabilities.ItemCapability;
import industrialnexus.neo.neoforge.energy.EnergyStorage;
import industrialnexus.neo.neoforge.items.wrapper.EmptyItemHandler;
import industrialnexus.neo.neoforge.fluids.capability.templates.EmptyFluidHandler;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.energy.IEnergyStorage;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.IFluidHandlerItem;
import net.minecraftforge.items.IItemHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/** The storages of the bundled mods, for other mods. */
final class Exposed {
    private static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath("industrialnexus", "storage");
    private static final EnergyStorage NO_ENERGY = new EnergyStorage(0);

    private Exposed() {}

    static void init() {
        MinecraftForge.EVENT_BUS.addGenericListener(BlockEntity.class, (AttachCapabilitiesEvent<BlockEntity> event) -> {
            BlockEntity entity = event.getObject();
            var block = entity.getBlockState().getBlock();
            if (!Capabilities.ItemHandler.BLOCK.isProvidedFor(block) && !Capabilities.FluidHandler.BLOCK.isProvidedFor(block) && !Capabilities.EnergyStorage.BLOCK.isProvidedFor(block)) return;
            Blocks storage = new Blocks(entity);
            event.addCapability(ID, storage);
            event.addListener(storage::invalidate);
        });
        MinecraftForge.EVENT_BUS.addGenericListener(ItemStack.class, (AttachCapabilitiesEvent<ItemStack> event) -> {
            var item = event.getObject().getItem();
            // Forge knows buckets itself.
            if (item.getClass() == net.minecraft.world.item.BucketItem.class) return;
            if (Capabilities.ItemHandler.ITEM.providedItems().contains(item) || Capabilities.FluidHandler.ITEM.providedItems().contains(item) || Capabilities.EnergyStorage.ITEM.providedItems().contains(item)) event.addCapability(ID, new Stacks(event.getObject()));
        });
    }

    private static final class Blocks implements ICapabilityProvider {
        private final BlockEntity entity;
        private final Map<Object, LazyOptional<?>> given = new HashMap<>();

        private Blocks(BlockEntity entity) { this.entity = entity; }

        private <T> @Nullable T find(BlockCapability<T, @Nullable Direction> capability, @Nullable Direction side) {
            var level = entity.getLevel();
            return level == null || entity.isRemoved() || !capability.isProvidedFor(entity.getBlockState().getBlock()) ? null : capability.getCapability(level, entity.getBlockPos(), entity.getBlockState(), entity, side);
        }

        @Override
        public <T> @NotNull LazyOptional<T> getCapability(@NotNull Capability<T> wanted, @Nullable Direction side) {
            if (wanted == ForgeCapabilities.ITEM_HANDLER) return give(wanted, Capabilities.ItemHandler.BLOCK, side, EmptyItemHandler.INSTANCE, Items::new);
            if (wanted == ForgeCapabilities.FLUID_HANDLER) return give(wanted, Capabilities.FluidHandler.BLOCK, side, EmptyFluidHandler.INSTANCE, Fluids::new);
            if (wanted == ForgeCapabilities.ENERGY) return give(wanted, Capabilities.EnergyStorage.BLOCK, side, NO_ENERGY, Energy::new);
            return LazyOptional.empty();
        }

        /** What is behind a side may change, so it is looked up again for every use. */
        private <T, H> LazyOptional<T> give(Capability<T> wanted, BlockCapability<H, @Nullable Direction> capability, @Nullable Direction side, H none, Function<Supplier<H>, Object> view) {
            if (find(capability, side) == null) return LazyOptional.empty();
            return given.computeIfAbsent(Arrays.asList(wanted, side), k -> LazyOptional.of(() -> view.apply(() -> {
                H now = find(capability, side);
                return now == null ? none : now;
            }))).cast();
        }

        private void invalidate() {
            var old = List.copyOf(given.values());
            given.clear();
            old.forEach(LazyOptional::invalidate);
        }
    }

    private record Stacks(ItemStack stack) implements ICapabilityProvider {
        @Override
        public <T> @NotNull LazyOptional<T> getCapability(@NotNull Capability<T> wanted, @Nullable Direction side) {
            if (wanted == ForgeCapabilities.ITEM_HANDLER) return give(Capabilities.ItemHandler.ITEM, h -> new Items(() -> h));
            if (wanted == ForgeCapabilities.FLUID_HANDLER_ITEM || wanted == ForgeCapabilities.FLUID_HANDLER) return give(Capabilities.FluidHandler.ITEM, FluidItem::new);
            if (wanted == ForgeCapabilities.ENERGY) return give(Capabilities.EnergyStorage.ITEM, h -> new Energy(() -> h));
            return LazyOptional.empty();
        }

        private <T, H> LazyOptional<T> give(ItemCapability<H, Void> capability, Function<H, Object> view) {
            if (!capability.providedItems().contains(stack.getItem())) return LazyOptional.empty();
            H handler = capability.getCapability(stack, null);
            return handler == null ? LazyOptional.empty() : LazyOptional.of(() -> view.apply(handler)).cast();
        }
    }

    private record Items(Supplier<industrialnexus.neo.neoforge.items.IItemHandler> handler) implements IItemHandler {
        @Override
        public int getSlots() { return handler.get().getSlots(); }

        @Override
        public ItemStack getStackInSlot(int slot) { return handler.get().getStackInSlot(slot); }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) { return handler.get().insertItem(slot, stack, simulate); }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) { return handler.get().extractItem(slot, amount, simulate); }

        @Override
        public int getSlotLimit(int slot) { return handler.get().getSlotLimit(slot); }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) { return handler.get().isItemValid(slot, stack); }
    }

    private static class Fluids implements IFluidHandler {
        private final Supplier<industrialnexus.neo.neoforge.fluids.capability.IFluidHandler> handler;

        private Fluids(Supplier<industrialnexus.neo.neoforge.fluids.capability.IFluidHandler> handler) { this.handler = handler; }

        @Override
        public int getTanks() { return handler.get().getTanks(); }

        @Override
        public FluidStack getFluidInTank(int tank) { return Kind.toForge(handler.get().getFluidInTank(tank)); }

        @Override
        public int getTankCapacity(int tank) { return handler.get().getTankCapacity(tank); }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            var fluid = Kind.toNeo(stack);
            return !fluid.isEmpty() && handler.get().isFluidValid(tank, fluid);
        }

        @Override
        public int fill(FluidStack stack, FluidAction action) {
            var fluid = Kind.toNeo(stack);
            return fluid.isEmpty() ? 0 : handler.get().fill(fluid, Kind.toNeo(action));
        }

        @Override
        public FluidStack drain(FluidStack stack, FluidAction action) {
            var fluid = Kind.toNeo(stack);
            return fluid.isEmpty() ? FluidStack.EMPTY : Kind.toForge(handler.get().drain(fluid, Kind.toNeo(action)));
        }

        /** Tried first: a fluid that cannot cross must not be lost. */
        @Override
        public FluidStack drain(int amount, FluidAction action) {
            FluidStack found = Kind.toForge(handler.get().drain(amount, Kind.toNeo(FluidAction.SIMULATE)));
            return found.isEmpty() || action.simulate() ? found : drain(found, action);
        }
    }

    private static final class FluidItem extends Fluids implements IFluidHandlerItem {
        private final industrialnexus.neo.neoforge.fluids.capability.IFluidHandlerItem handler;

        private FluidItem(industrialnexus.neo.neoforge.fluids.capability.IFluidHandlerItem handler) {
            super(() -> handler);
            this.handler = handler;
        }

        @Override
        public ItemStack getContainer() { return handler.getContainer(); }
    }

    private record Energy(Supplier<industrialnexus.neo.neoforge.energy.IEnergyStorage> storage) implements IEnergyStorage {
        @Override
        public int receiveEnergy(int amount, boolean simulate) { return storage.get().receiveEnergy(amount, simulate); }

        @Override
        public int extractEnergy(int amount, boolean simulate) { return storage.get().extractEnergy(amount, simulate); }

        @Override
        public int getEnergyStored() { return storage.get().getEnergyStored(); }

        @Override
        public int getMaxEnergyStored() { return storage.get().getMaxEnergyStored(); }

        @Override
        public boolean canExtract() { return storage.get().canExtract(); }

        @Override
        public boolean canReceive() { return storage.get().canReceive(); }
    }
}
