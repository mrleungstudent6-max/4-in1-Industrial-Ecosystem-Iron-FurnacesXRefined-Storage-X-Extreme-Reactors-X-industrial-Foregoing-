package industrialnexus.extremereactors.entity;

import industrialnexus.extremereactors.machine.PortAccess;
import industrialnexus.extremereactors.machine.Items;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.items.IItemHandler;
import industrialnexus.extremereactors.machine.EnergyStore;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;

/** Charges an item and moves it to the second slot when it is full. */
public class ChargingPortEntity extends PartEntity {
    private final Items items = new Items(2) {
        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return slot == 0 && stack.getCapability(Capabilities.EnergyStorage.ITEM) != null;
        }

        @Override
        public int getSlotLimit(int slot) {
            return 1;
        }

        @Override
        protected void onContentsChanged(int slot) {
            save();
        }
    };

    public ChargingPortEntity(BlockPos pos, BlockState state) {
        super(pos, state);
    }

    @Override
    public void serverTick() {
        EnergyStore energy = machine().energy();
        if (energy == null || items.count(0) == 0) {
            return;
        }
        IEnergyStorage target = items.getStackInSlot(0).getCapability(Capabilities.EnergyStorage.ITEM);
        if (target != null && energy.amount() > 0) {
            energy.push(target, machine().chargeRate());
            save();
        }
        if (target == null || target.getEnergyStored() >= target.getMaxEnergyStored()) {
            eject();
        }
    }

    private void eject() {
        if (items.count(1) == 0 && items.count(0) > 0) {
            ItemStack item = items.getStackInSlot(0);
            items.setStackInSlot(0, ItemStack.EMPTY);
            items.setStackInSlot(1, item);
        }
    }

    @Override
    public Items items() {
        return items;
    }

    @Override
    public IItemHandler itemHandler() {
        // Pipes may only take what is ready.
        return new PortAccess.Slots(items, 0, 2, 1);
    }

    @Override
    public boolean hasMenu() {
        return true;
    }

    @Override
    public int[] slotPositions() {
        return new int[]{62, 42, 146, 42};
    }

    @Override
    public void action(net.minecraft.server.level.ServerPlayer player, String action, int value, String text) {
        if (action.equals("eject")) {
            eject();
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
