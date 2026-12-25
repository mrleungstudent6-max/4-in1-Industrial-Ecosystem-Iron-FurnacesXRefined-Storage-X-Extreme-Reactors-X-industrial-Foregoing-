package industrialnexus.neo.forge;

import industrialnexus.neo.neoforge.capabilities.BlockCapability;
import industrialnexus.neo.neoforge.capabilities.Capabilities;
import industrialnexus.neo.neoforge.capabilities.ItemCapability;
import industrialnexus.neo.neoforge.transfer.ResourceHandler;
import industrialnexus.neo.neoforge.transfer.access.ItemAccess;
import industrialnexus.neo.neoforge.transfer.energy.EnergyHandler;
import industrialnexus.neo.neoforge.transfer.fluid.FluidResource;
import industrialnexus.neo.neoforge.transfer.item.ItemResource;
import industrialnexus.neo.neoforge.transfer.transaction.Transaction;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.function.ToIntFunction;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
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
import org.jspecify.annotations.Nullable;

/** The storages of the bundled mods, for other mods. */
final class Exposed {
    private static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath("industrialnexus", "storage");

    private Exposed() {}

    static void init() {
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.addGenericListener(net.minecraft.world.level.block.entity.BlockEntity.class, (AttachCapabilitiesEvent<net.minecraft.world.level.block.entity.BlockEntity> event) -> {
            BlockEntity entity = event.getObject();
            var block = entity.getBlockState().getBlock();
            if (!Capabilities.Item.BLOCK.isProvidedFor(block) && !Capabilities.Fluid.BLOCK.isProvidedFor(block) && !Capabilities.Energy.BLOCK.isProvidedFor(block)) return;
            Blocks storage = new Blocks(entity);
            event.addCapability(ID, storage);
            event.addListener(storage::invalidate);
        });
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.addGenericListener(net.minecraft.world.item.ItemStack.class, (AttachCapabilitiesEvent<net.minecraft.world.item.ItemStack> event) -> {
            ItemStack stack = event.getObject();
            var item = stack.getItem();
            if (Capabilities.Item.ITEM.providedItems().contains(item) || Capabilities.Fluid.ITEM.providedItems().contains(item) || Capabilities.Energy.ITEM.providedItems().contains(item)) event.addCapability(ID, new Stacks(stack));
        });
    }

    /** Forge asks outside of transactions, but another mod may do so while one of ours is asking it. */
    private static int attempt(boolean simulate, ToIntFunction<Transaction> work) {
        if (Transaction.getLifecycle() == Transaction.Lifecycle.CLOSING) return 0;
        try (Transaction transaction = Transaction.open(Transaction.getCurrentOpenedTransaction())) {
            int moved = work.applyAsInt(transaction);
            if (!simulate && moved > 0) transaction.commit();
            return moved;
        }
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
        public <T> LazyOptional<T> getCapability(Capability<T> wanted, @Nullable Direction side) {
            if (wanted == ForgeCapabilities.ITEM_HANDLER) return give(wanted, Capabilities.Item.BLOCK, side, Items::new);
            if (wanted == ForgeCapabilities.FLUID_HANDLER) return give(wanted, Capabilities.Fluid.BLOCK, side, Fluids::new);
            if (wanted == ForgeCapabilities.ENERGY) return give(wanted, Capabilities.Energy.BLOCK, side, h -> new Energy(h, () -> {}));
            return LazyOptional.empty();
        }

        /** What is behind a side may change, so it is looked up again for every use. */
        private <T, H> LazyOptional<T> give(Capability<T> wanted, BlockCapability<H, @Nullable Direction> capability, @Nullable Direction side, Function<Supplier<@Nullable H>, Object> view) {
            if (find(capability, side) == null) return LazyOptional.empty();
            return given.computeIfAbsent(java.util.Arrays.asList(wanted, side), k -> LazyOptional.of(() -> view.apply(() -> find(capability, side)))).cast();
        }

        private void invalidate() {
            var old = java.util.List.copyOf(given.values());
            given.clear();
            old.forEach(LazyOptional::invalidate);
        }
    }

    private static final class Stacks implements ICapabilityProvider {
        private final ItemStack stack;

        private Stacks(ItemStack stack) { this.stack = stack; }

        @Override
        public <T> LazyOptional<T> getCapability(Capability<T> wanted, @Nullable Direction side) {
            if (stack.getCount() != 1) return LazyOptional.empty();
            if (wanted == ForgeCapabilities.ITEM_HANDLER) return give(Capabilities.Item.ITEM, (handler, access) -> new Items(() -> handler) {
                @Override
                protected void changed() { write(access); }
            });
            if (wanted == ForgeCapabilities.FLUID_HANDLER_ITEM || wanted == ForgeCapabilities.FLUID_HANDLER) return give(Capabilities.Fluid.ITEM, (handler, access) -> new FluidItem(() -> handler, access));
            if (wanted == ForgeCapabilities.ENERGY) return give(Capabilities.Energy.ITEM, (handler, access) -> new Energy(() -> handler, () -> write(access)));
            return LazyOptional.empty();
        }

        private <T, H> LazyOptional<T> give(ItemCapability<H, ItemAccess> capability, java.util.function.BiFunction<H, ItemAccess, Object> view) {
            if (!capability.providedItems().contains(stack.getItem())) return LazyOptional.empty();
            ItemAccess access = ItemAccess.forStack(stack.copy());
            H handler = capability.getCapability(stack, access);
            return handler == null ? LazyOptional.empty() : LazyOptional.of(() -> view.apply(handler, access)).cast();
        }

        /** Forge expects that the stack itself changes. */
        @SuppressWarnings({"unchecked", "rawtypes"})
        private void write(ItemAccess access) {
            if (!access.getResource().is(stack.getItem())) return;
            ItemStack changed = access.getResource().toStack(1);
            Set<DataComponentType<?>> types = new HashSet<>(stack.getComponents().keySet());
            types.addAll(changed.getComponents().keySet());
            for (DataComponentType type : types) stack.set(type, changed.get(type));
        }
    }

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
            return h == null || tank >= h.size() ? FluidStack.EMPTY : Kind.toForge(h.getResource(tank), h.getAmountAsInt(tank));
        }

        @Override
        public int getTankCapacity(int tank) {
            var h = handler.get();
            return h == null || tank >= h.size() ? 0 : h.getCapacityAsInt(tank, h.getResource(tank));
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            var h = handler.get();
            FluidResource fluid = Kind.toNeo(stack);
            return h != null && tank < h.size() && !fluid.isEmpty() && h.isValid(tank, fluid);
        }

        @Override
        public int fill(FluidStack stack, FluidAction action) {
            var h = handler.get();
            FluidResource fluid = Kind.toNeo(stack);
            return h == null || fluid.isEmpty() ? 0 : attempt(action.simulate(), t -> h.insert(fluid, stack.getAmount(), t));
        }

        @Override
        public FluidStack drain(FluidStack stack, FluidAction action) { return drain(Kind.toNeo(stack), stack.getAmount(), action); }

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
            return h == null || !Kind.isPlain(fluid) || amount <= 0 ? FluidStack.EMPTY : Kind.toForge(fluid, attempt(action.simulate(), t -> h.extract(fluid, amount, t)));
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
