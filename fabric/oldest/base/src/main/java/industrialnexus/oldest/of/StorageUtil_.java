package industrialnexus.oldest.of;

import java.util.Iterator;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageView;
import org.jetbrains.annotations.Nullable;

public final class StorageUtil_ {
    private StorageUtil_() {}

    public static @Nullable Object findStoredResource(@Nullable Storage storage) {
        if (storage != null) for (Iterator views = Storage_.iterator(storage); views.hasNext();) if (views.next() instanceof StorageView<?> view && !view.isResourceBlank()) return view.getResource();
        return null;
    }
}
