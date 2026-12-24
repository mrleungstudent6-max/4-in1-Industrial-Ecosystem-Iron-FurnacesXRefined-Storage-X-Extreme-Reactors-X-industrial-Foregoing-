package industrialnexus.oldest.of;

import industrialnexus.oldest.Listed;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.function.Consumer;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;

public final class Storage_ {
    private Storage_() {}

    public static Iterator iterator(Storage storage) { return storage instanceof Listed ours ? ours.iterator() : look(storage); }

    /** This version wants a transaction for looking. */
    @SuppressWarnings("deprecation")
    public static Iterator look(Storage storage) {
        List<Object> views = new ArrayList<>();
        try (Transaction look = Transaction.openNested(Transaction.getCurrentUnsafe())) { for (Object view : storage.iterable(look)) views.add(view); }
        return views.iterator();
    }

    public static void forEach(Storage storage, Consumer what) { iterator(storage).forEachRemaining(what); }

    public static Iterator impl_iterator(Storage storage, TransactionContext transaction) { return ((Listed) storage).iterator(); }
}
