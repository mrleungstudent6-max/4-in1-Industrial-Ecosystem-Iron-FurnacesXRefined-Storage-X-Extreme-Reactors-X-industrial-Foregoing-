package industrialnexus.back.of;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.MapLike;
import com.mojang.serialization.RecordBuilder;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Stream;

@SuppressWarnings({"unchecked", "rawtypes"})
public final class MapCodec_ {
    private MapCodec_() {}

    public static MapCodec validate(MapCodec codec, Function check) { return codec.flatXmap(check, check); }

    public static MapCodec recursive(String name, Function make) { return new Recursive(name, make); }

    private static final class Recursive<T> extends MapCodec<T> {
        private final String name;
        private final Supplier<MapCodec<T>> inner;

        private Recursive(String name, Function<Codec<T>, MapCodec<T>> make) {
            this.name = name;
            inner = com.google.common.base.Suppliers.memoize(() -> make.apply(codec()));
        }

        @Override
        public <S> Stream<S> keys(DynamicOps<S> ops) { return inner.get().keys(ops); }

        @Override
        public <S> DataResult<T> decode(DynamicOps<S> ops, MapLike<S> in) { return inner.get().decode(ops, in); }

        @Override
        public <S> RecordBuilder<S> encode(T value, DynamicOps<S> ops, RecordBuilder<S> out) { return inner.get().encode(value, ops, out); }

        @Override
        public String toString() { return "Recursive[" + name + "]"; }
    }
}
