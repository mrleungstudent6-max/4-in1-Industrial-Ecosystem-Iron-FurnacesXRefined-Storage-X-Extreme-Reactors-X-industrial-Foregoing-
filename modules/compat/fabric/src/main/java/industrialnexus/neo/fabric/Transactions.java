package industrialnexus.neo.fabric;

import com.google.common.collect.MapMaker;
import java.util.Map;
import java.util.function.Function;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;

/** NeoForge tries a move first and then makes it; Fabric makes it and may take it back. */
final class Transactions {
    private Transactions() {}

    interface Move { long run(long amount, Transaction transaction); }

    /** False while Fabric closes a transaction; nothing can be moved then. */
    static boolean ready() {
        var state = Transaction.getLifecycle();
        return state == Transaction.Lifecycle.NONE || state == Transaction.Lifecycle.OPEN;
    }

    /** Moves whole units only: Fabric counts fluids in 1/81000 of a bucket. */
    @SuppressWarnings("deprecation")
    static int move(int amount, int unit, boolean simulate, Move move) {
        if (amount <= 0 || !ready()) return 0;
        long moved;
        try (Transaction transaction = Transaction.openNested(Transaction.getCurrentUnsafe())) {
            moved = move.run((long) amount * unit, transaction);
            if (moved % unit == 0) {
                if (!simulate) transaction.commit();
                return (int) (moved / unit);
            }
        }
        long whole = moved - moved % unit;
        if (whole == 0) return 0;
        try (Transaction transaction = Transaction.openNested(Transaction.getCurrentUnsafe())) {
            if (move.run(whole, transaction) != whole) return 0;
            if (!simulate) transaction.commit();
            return (int) (whole / unit);
        }
    }

    /** One storage for each handler, so that everyone who looks it up during a transaction sees what the others did. */
    static final class Shared<H, S> {
        private final Map<H, S> known = new MapMaker().weakKeys().weakValues().makeMap();
        private final Function<H, S> factory;
        Shared(Function<H, S> factory) { this.factory = factory; }
        S get(H handler) { return known.computeIfAbsent(handler, factory); }
    }
}
