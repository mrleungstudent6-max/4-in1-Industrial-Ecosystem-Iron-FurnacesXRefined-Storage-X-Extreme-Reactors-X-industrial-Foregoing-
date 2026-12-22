package industrialnexus.extremereactors.entity;

import industrialnexus.extremereactors.machine.EnergyStore;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;
import net.neoforged.neoforge.transfer.transaction.Transaction;

/** Charges an item and moves it to the second slot when it is full. */
public class ChargingPortEntity extends PartEntity {
    private final ItemStacksResourceHandler items = new ItemStacksResourceHandler(2) {
        @Override
        public boolean isValid(int index, ItemResource resource) {
            return index == 0 && ItemAccess.forStack(resource.toStack()).getCapability(Capabilities.Energy.ITEM) != null;
        }

        @Override
        protected int getCapacity(int index, ItemResource resource) {
            return 1;
        }

        @Override
        protected void onContentsChanged(int index, ItemStack previous) {
            save();
        }
    };

    public ChargingPortEntity(BlockPos pos, BlockState state) {
        super(pos, state);
    }

    @Override
    public void serverTick() {
        EnergyStore energy = machine().energy();
        if (energy == null || items.getAmountAsInt(0) == 0) {
            return;
        }
        EnergyHandler target = ItemAccess.forHandlerIndexStrict(items, 0).getCapability(Capabilities.Energy.ITEM);
        if (target != null && energy.amount() > 0) {
            int amount = (int) Math.min(machine().chargeRate(), energy.amount());
            EnergyHandler source = energy.access(0, amount);
            try (Transaction transaction = Transaction.openRoot()) {
                int accepted = target.insert(amount, transaction);
                if (accepted > 0 && source.extract(accepted, transaction) == accepted) {
                    transaction.commit();
                }
            }
        }
        if (target == null || target.getAmountAsLong() >= target.getCapacityAsLong()) {
            eject();
        }
    }

    private void eject() {
        if (items.getAmountAsInt(1) == 0 && items.getAmountAsInt(0) > 0) {
            ItemResource item = items.getResource(0);
            items.set(0, ItemResource.EMPTY, 0);
            items.set(1, item, 1);
        }
    }

    /** Pipes may only take what is ready. */
    private final class Outside extends net.neoforged.neoforge.transfer.DelegatingResourceHandler<ItemResource> {
        private Outside() {
            super(items);
        }

        @Override
        public int extract(int index, ItemResource resource, int amount, net.neoforged.neoforge.transfer.transaction.TransactionContext transaction) {
            return index == 1 ? super.extract(index, resource, amount, transaction) : 0;
        }
    }

    @Override
    public ItemStacksResourceHandler items() {
        return items;
    }

    @Override
    public ResourceHandler<ItemResource> itemHandler() {
        return new Outside();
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
