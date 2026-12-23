package industrialnexus.back;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.SynchedEntityData;

public record SynchedEntityData$Builder(SynchedEntityData data) {
    @SuppressWarnings({"unchecked", "rawtypes"})
    public SynchedEntityData$Builder define(EntityDataAccessor key, Object value) {
        data.define(key, value);
        return this;
    }
}
