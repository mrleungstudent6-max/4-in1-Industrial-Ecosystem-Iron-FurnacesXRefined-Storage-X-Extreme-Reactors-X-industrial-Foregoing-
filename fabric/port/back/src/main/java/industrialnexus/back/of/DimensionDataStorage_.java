package industrialnexus.back.of;

import industrialnexus.back.Back;
import industrialnexus.back.SavedData$Factory;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.storage.DimensionDataStorage;

@SuppressWarnings({"unchecked", "rawtypes"})
public final class DimensionDataStorage_ {
    private DimensionDataStorage_() {}

    public static SavedData computeIfAbsent(DimensionDataStorage storage, SavedData$Factory factory, String name) {
        SavedData$Factory<SavedData> f = factory;
        return storage.computeIfAbsent(tag -> f.deserializer().apply(tag, Back.registries()), f.constructor(), name);
    }
}
