package industrialnexus.older.of;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageView;

public final class Storage_ {
    private Storage_() {}

    public static Iterable nonEmptyViews(Storage storage) {
        List<StorageView<?>> views = new ArrayList<>();
        for (Object o : storage) if (o instanceof StorageView<?> view && !view.isResourceBlank() && view.getAmount() > 0) views.add(view);
        return views;
    }
}
