package industrialnexus.older.of;

import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageView;
import net.fabricmc.fabric.api.transfer.v1.storage.base.ResourceAmount;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import org.jetbrains.annotations.Nullable;

public final class StorageUtil_ {
    private StorageUtil_() {}

    @SuppressWarnings("unchecked")
    public static @Nullable ResourceAmount extractAny(@Nullable Storage storage, long max, TransactionContext transaction) {
        if (storage != null) for (Object o : Storage_.nonEmptyViews(storage)) {
            StorageView view = (StorageView) o;
            Object what = view.getResource();
            long amount = view.extract(what, max, transaction);
            if (amount > 0) return new ResourceAmount(what, amount);
        }
        return null;
    }
}
