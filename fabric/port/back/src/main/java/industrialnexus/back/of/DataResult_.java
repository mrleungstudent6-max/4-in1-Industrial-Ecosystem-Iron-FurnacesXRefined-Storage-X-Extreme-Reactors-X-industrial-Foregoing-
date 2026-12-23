package industrialnexus.back.of;

import com.mojang.serialization.DataResult;
import industrialnexus.back.Back;
import industrialnexus.back.DataResult$Error;
import java.util.Optional;
import java.util.function.Consumer;

@SuppressWarnings({"unchecked", "rawtypes"})
public final class DataResult_ {
    private DataResult_() {}

    public static Object getOrThrow(DataResult result) {
        Optional<DataResult.PartialResult> error = result.error();
        if (error.isPresent()) throw new IllegalStateException(error.get().message());
        return result.result().get();
    }

    public static DataResult ifSuccess(DataResult result, Consumer to) {
        result.result().ifPresent(to);
        return result;
    }

    public static Optional resultOrPartial(DataResult result) { return result.resultOrPartial((Consumer) message -> {}); }

    /** The same method, but what is in it has another type. */
    public static Optional error(DataResult result) { return ((Optional<DataResult.PartialResult>) result.error()).map(e -> new DataResult$Error(e.message())); }
}
