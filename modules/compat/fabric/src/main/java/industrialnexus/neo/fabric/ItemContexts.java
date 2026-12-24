package industrialnexus.neo.fabric;

import industrialnexus.neo.neoforge.transfer.access.ItemAccess;
import industrialnexus.neo.neoforge.transfer.item.ItemResource;
import java.util.List;
import net.fabricmc.fabric.api.transfer.v1.context.ContainerItemContext;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.base.SingleSlotStorage;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;

/** The place in which an item lies, such as the hand of a player who fills a tank. */
final class ItemContexts {
    private ItemContexts() {}

    record Access(ContainerItemContext context) implements ItemAccess {
        @Override
        public ItemResource getResource() { return Kind.ITEM.toResource().apply(context.getItemVariant()); }

        @Override
        public int getAmount() { return (int) Math.min(Integer.MAX_VALUE, context.getMainSlot().getAmount()); }

        @Override
        public int insert(ItemResource resource, int amount, industrialnexus.neo.neoforge.transfer.transaction.TransactionContext transaction) {
            return amount <= 0 ? 0 : (int) context.insert(Kind.ITEM.toVariant().apply(resource), amount, Transactions.toFabric(transaction));
        }

        @Override
        public int extract(ItemResource resource, int amount, industrialnexus.neo.neoforge.transfer.transaction.TransactionContext transaction) {
            return amount <= 0 ? 0 : (int) context.extract(Kind.ITEM.toVariant().apply(resource), amount, Transactions.toFabric(transaction));
        }
    }

    record Context(ItemAccess access) implements ContainerItemContext, SingleSlotStorage<ItemVariant> {
        @Override
        public SingleSlotStorage<ItemVariant> getMainSlot() { return this; }

        @Override
        public ItemVariant getItemVariant() { return getResource(); }

        @Override
        public long insertOverflow(ItemVariant variant, long amount, TransactionContext transaction) { return 0; }

        @Override
        public List<SingleSlotStorage<ItemVariant>> getAdditionalSlots() { return List.of(); }

        @Override
        public long insert(ItemVariant variant, long amount, TransactionContext transaction) {
            return amount <= 0 ? 0 : access.insert(Kind.ITEM.toResource().apply(variant), (int) Math.min(Integer.MAX_VALUE, amount), Transactions.toNeo(transaction));
        }

        @Override
        public long extract(ItemVariant variant, long amount, TransactionContext transaction) {
            return amount <= 0 ? 0 : access.extract(Kind.ITEM.toResource().apply(variant), (int) Math.min(Integer.MAX_VALUE, amount), Transactions.toNeo(transaction));
        }

        @Override
        public boolean isResourceBlank() { return access.getResource().isEmpty(); }

        @Override
        public ItemVariant getResource() { return Kind.ITEM.toVariant().apply(access.getResource()); }

        @Override
        public long getAmount() { return access.getAmount(); }

        @Override
        public long getCapacity() { return Math.max(access.getAmount(), access.getResource().isEmpty() ? 64 : access.getResource().getMaxStackSize()); }
    }
}
