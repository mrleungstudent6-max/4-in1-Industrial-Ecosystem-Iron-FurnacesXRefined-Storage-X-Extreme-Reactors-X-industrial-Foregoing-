package industrialnexus.older.of;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import java.util.UUID;

public final class UUIDUtil_ {
    public static final Codec STRING_CODEC = Codec.STRING.comapFlatMap(text -> {
        try { return DataResult.success(UUID.fromString(text)); } catch (IllegalArgumentException e) { return DataResult.error("Not a UUID: " + text); }
    }, UUID::toString);

    private UUIDUtil_() {}
}
