package industrialnexus.back.of;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.MapLike;
import com.mojang.serialization.RecordBuilder;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Stream;
import net.minecraft.util.ExtraCodecs;

@SuppressWarnings({"unchecked", "rawtypes"})
public final class Codec_ {
    private Codec_() {}

    public static Codec lazyInitialized(Supplier make) { return ExtraCodecs.lazyInitializedCodec(make); }

    /** What newer versions do with an optional field: a wrong value is not taken for none. */
    public static MapCodec optionalFieldOf(Codec codec, String name) { return new Field(name, codec, false); }

    public static MapCodec optionalFieldOf(Codec codec, String name, Object other) { return other(new Field(name, codec, false), other); }

    public static MapCodec lenientOptionalFieldOf(Codec codec, String name) { return new Field(name, codec, true); }

    public static MapCodec optionalField(String name, Codec codec, boolean lenient) { return new Field(name, codec, lenient); }

    private static MapCodec other(MapCodec<Optional<Object>> codec, Object other) { return codec.xmap(o -> o.orElse(other), o -> o.equals(other) ? Optional.empty() : Optional.of(o)); }

    public static Codec listOf(Codec codec, int min, int max) {
        return ExtraCodecs.validate((Codec<List>) codec.listOf(), list -> list.size() < min || list.size() > max ? DataResult.error(() -> "A list of " + list.size() + " and not of " + min + " to " + max) : DataResult.success(list));
    }

    public static Codec validate(Codec codec, Function check) { return ExtraCodecs.validate(codec, check); }

    /** Newer versions give map codecs here. */
    public static Codec dispatch(Codec codec, Function type, Function codecs) { return codec.dispatch(type, key -> codec(codecs.apply(key))); }

    public static Codec dispatch(Codec codec, String name, Function type, Function codecs) { return codec.dispatch(name, type, key -> codec(codecs.apply(key))); }

    public static MapCodec dispatchMap(Codec codec, Function type, Function codecs) { return codec.dispatchMap(type, key -> codec(codecs.apply(key))); }

    public static MapCodec dispatchMap(Codec codec, String name, Function type, Function codecs) { return codec.dispatchMap(name, type, key -> codec(codecs.apply(key))); }

    private static Object codec(Object o) { return o instanceof MapCodec map ? map.codec() : o; }

    private static final class Field<T> extends MapCodec<Optional<T>> {
        private final String name;
        private final Codec<T> codec;
        private final boolean lenient;

        private Field(String name, Codec<T> codec, boolean lenient) {
            this.name = name;
            this.codec = codec;
            this.lenient = lenient;
        }

        @Override
        public <S> Stream<S> keys(DynamicOps<S> ops) { return Stream.of(ops.createString(name)); }

        @Override
        public <S> DataResult<Optional<T>> decode(DynamicOps<S> ops, MapLike<S> in) {
            S value = in.get(name);
            if (value == null) return DataResult.success(Optional.empty());
            DataResult<T> result = codec.parse(ops, value);
            return lenient && result.error().isPresent() ? DataResult.success(Optional.empty()) : result.map(Optional::of);
        }

        @Override
        public <S> RecordBuilder<S> encode(Optional<T> value, DynamicOps<S> ops, RecordBuilder<S> out) { return value.isPresent() ? out.add(name, codec.encodeStart(ops, value.get())) : out; }

        @Override
        public String toString() { return "OptionalField[" + name + "]"; }
    }
}
