package industrialnexus.back.of;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import java.util.Optional;

@SuppressWarnings({"unchecked", "rawtypes"})
public final class ExtraCodecs_ {
    private ExtraCodecs_() {}

    public static Codec optionalEmptyMap(Codec codec) { return emptyMap(codec); }

    /** Nothing is written as an empty map. */
    static <T> Codec<Optional<T>> emptyMap(Codec<T> codec) {
        return new Codec<>() {
            @Override
            public <S> DataResult<Pair<Optional<T>, S>> decode(DynamicOps<S> ops, S in) {
                var map = ops.getMap(in).result();
                if (map.isPresent() && map.get().entries().findAny().isEmpty()) return DataResult.success(Pair.of(Optional.empty(), in));
                return codec.decode(ops, in).map(p -> p.mapFirst(Optional::of));
            }

            @Override
            public <S> DataResult<S> encode(Optional<T> value, DynamicOps<S> ops, S prefix) { return value.isEmpty() ? DataResult.success(ops.emptyMap()) : codec.encode(value.get(), ops, prefix); }
        };
    }
}
