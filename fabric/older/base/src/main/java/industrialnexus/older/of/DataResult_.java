package industrialnexus.older.of;

import com.mojang.serialization.DataResult;
import java.util.function.Supplier;

public final class DataResult_ {
    private DataResult_() {}

    public static DataResult error(Supplier message) { return DataResult.error((String) message.get()); }

    public static DataResult error(Supplier message, Object partial) { return DataResult.error((String) message.get(), partial); }
}
