package industrialnexus.neo.fabric;

import industrialnexus.neo.neoforge.transfer.transaction.Transaction;
import industrialnexus.neo.neoforge.transfer.transaction.TransactionContext;
import industrialnexus.neo.neoforge.transfer.transaction.TransactionManager;
import industrialnexus.neo.neoforge.transfer.transaction.TransactionTwin;
import java.util.List;

/** Pairs the transactions of the bundled mods with those of Fabric, so that both kinds of storage can take part in one move. */
final class Transactions {
    private Transactions() {}

    private record Twin(net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext fabric, boolean owned) implements TransactionTwin {
        @Override
        public void close(boolean aborted) {
            if (!owned) return;
            var transaction = (net.fabricmc.fabric.api.transfer.v1.transaction.Transaction) fabric;
            if (aborted) transaction.abort();
            else transaction.commit();
        }

        @Override
        public boolean delayRootCommit(Runnable work) {
            if (owned) return false;
            fabric.addOuterCloseCallback(result -> work.run());
            return true;
        }
    }

    private static net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext fabric(Transaction transaction) { return transaction.twin instanceof Twin twin ? twin.fabric : null; }

    /** False while Fabric closes a transaction; nothing can be moved then. */
    static boolean ready() {
        var state = net.fabricmc.fabric.api.transfer.v1.transaction.Transaction.getLifecycle();
        return state == net.fabricmc.fabric.api.transfer.v1.transaction.Transaction.Lifecycle.NONE || state == net.fabricmc.fabric.api.transfer.v1.transaction.Transaction.Lifecycle.OPEN;
    }

    @SuppressWarnings("deprecation")
    static net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext toFabric(TransactionContext context) {
        var parent = net.fabricmc.fabric.api.transfer.v1.transaction.Transaction.getCurrentUnsafe();
        for (Transaction transaction : TransactionManager.getManagerForThread().openTransactions()) {
            if (fabric(transaction) == null) {
                parent = net.fabricmc.fabric.api.transfer.v1.transaction.Transaction.openNested(parent);
                transaction.twin = new Twin(parent, true);
            }
            if (transaction == context) return fabric(transaction);
        }
        throw new IllegalStateException("The transaction is not open");
    }

    static Transaction toNeo(net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext context) {
        TransactionManager manager = TransactionManager.getManagerForThread();
        Transaction result = null;
        for (int depth = 0; depth <= context.nestingDepth(); depth++) {
            var fabric = context.getOpenTransaction(depth);
            Transaction known = null;
            List<Transaction> open = manager.openTransactions();
            for (Transaction transaction : open) if (fabric(transaction) == fabric) known = transaction;
            if (known == null) {
                Transaction made = known = Transaction.open(open.isEmpty() ? null : open.getLast());
                made.twin = new Twin(fabric, false);
                fabric.addCloseCallback((closing, outcome) -> {
                    if (outcome.wasCommitted()) made.commit();
                    else made.close();
                });
            }
            result = known;
        }
        return result;
    }
}
