package industrialnexus.neo.fabric;

import industrialnexus.neo.neoforge.transfer.energy.EnergyHandler;
import team.reborn.energy.api.EnergyStorage;

/** One FE of the bundled mods is one unit of Tech Reborn Energy, the energy that most Fabric mods use. */
final class Energy {
    private Energy() {}

    record Handler(EnergyStorage storage) implements EnergyHandler {
        @Override
        public long getAmountAsLong() { return storage.getAmount(); }

        @Override
        public long getCapacityAsLong() { return storage.getCapacity(); }

        @Override
        public int insert(int amount, industrialnexus.neo.neoforge.transfer.transaction.TransactionContext transaction) {
            return amount <= 0 || !storage.supportsInsertion() || !Transactions.ready() ? 0 : (int) storage.insert(amount, Transactions.toFabric(transaction));
        }

        @Override
        public int extract(int amount, industrialnexus.neo.neoforge.transfer.transaction.TransactionContext transaction) {
            return amount <= 0 || !storage.supportsExtraction() || !Transactions.ready() ? 0 : (int) storage.extract(amount, Transactions.toFabric(transaction));
        }
    }

    record Storage(EnergyHandler handler) implements EnergyStorage {
        @Override
        public long insert(long amount, net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext transaction) {
            return amount <= 0 ? 0 : handler.insert((int) Math.min(Integer.MAX_VALUE, amount), Transactions.toNeo(transaction));
        }

        @Override
        public long extract(long amount, net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext transaction) {
            return amount <= 0 ? 0 : handler.extract((int) Math.min(Integer.MAX_VALUE, amount), Transactions.toNeo(transaction));
        }

        @Override
        public long getAmount() { return handler.getAmountAsLong(); }

        @Override
        public long getCapacity() { return handler.getCapacityAsLong(); }
    }
}
