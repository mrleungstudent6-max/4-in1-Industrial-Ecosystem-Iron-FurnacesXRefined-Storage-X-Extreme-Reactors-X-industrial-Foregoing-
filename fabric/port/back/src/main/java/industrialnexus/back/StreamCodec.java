package industrialnexus.back;

import com.mojang.datafixers.util.Function3;
import com.mojang.datafixers.util.Function4;
import com.mojang.datafixers.util.Function5;
import com.mojang.datafixers.util.Function6;
import com.google.common.base.Suppliers;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;

/** How something is written into a packet and read again. */
public interface StreamCodec<B, V> extends StreamDecoder<B, V>, StreamEncoder<B, V> {
    @FunctionalInterface
    interface CodecOperation<B, S, T> { StreamCodec<B, T> apply(StreamCodec<B, S> codec); }

    static <B, V> StreamCodec<B, V> of(StreamEncoder<B, V> encoder, StreamDecoder<B, V> decoder) {
        return new StreamCodec<>() {
            @Override
            public V decode(B in) { return decoder.decode(in); }

            @Override
            public void encode(B out, V value) { encoder.encode(out, value); }
        };
    }

    static <B, V> StreamCodec<B, V> ofMember(StreamMemberEncoder<B, V> encoder, StreamDecoder<B, V> decoder) { return of((out, value) -> encoder.encode(value, out), decoder); }

    static <B, V> StreamCodec<B, V> unit(V value) { return of((out, v) -> {}, in -> value); }

    static <B, V> StreamCodec<B, V> recursive(UnaryOperator<StreamCodec<B, V>> make) {
        return new StreamCodec<>() {
            private final Supplier<StreamCodec<B, V>> inner = Suppliers.memoize(() -> make.apply(this));

            @Override
            public V decode(B in) { return inner.get().decode(in); }

            @Override
            public void encode(B out, V value) { inner.get().encode(out, value); }
        };
    }

    default <O> StreamCodec<B, O> apply(CodecOperation<B, V, O> operation) { return operation.apply(this); }

    default <O> StreamCodec<B, O> map(Function<? super V, ? extends O> to, Function<? super O, ? extends V> from) { return of((out, value) -> encode(out, from.apply(value)), in -> to.apply(decode(in))); }

    default <U> StreamCodec<B, U> dispatch(Function<? super U, ? extends V> type, Function<? super V, ? extends StreamCodec<? super B, ? extends U>> codecs) {
        return of((out, value) -> {
            V kind = type.apply(value);
            encode(out, kind);
            @SuppressWarnings("unchecked")
            StreamCodec<? super B, U> codec = (StreamCodec<? super B, U>) codecs.apply(kind);
            codec.encode(out, value);
        }, in -> codecs.apply(decode(in)).decode(in));
    }

    @SuppressWarnings("unchecked")
    default <S extends B> StreamCodec<S, V> cast() { return (StreamCodec<S, V>) this; }

    static <B, C, P1> StreamCodec<B, C> composite(StreamCodec<? super B, P1> c1, Function<C, P1> g1, Function<P1, C> make) {
        return of((out, value) -> { c1.encode(out, g1.apply(value)); }, in -> make.apply(c1.decode(in)));
    }

    static <B, C, P1, P2> StreamCodec<B, C> composite(StreamCodec<? super B, P1> c1, Function<C, P1> g1, StreamCodec<? super B, P2> c2, Function<C, P2> g2, BiFunction<P1, P2, C> make) {
        return of((out, value) -> { c1.encode(out, g1.apply(value)); c2.encode(out, g2.apply(value)); }, in -> make.apply(c1.decode(in), c2.decode(in)));
    }

    static <B, C, P1, P2, P3> StreamCodec<B, C> composite(StreamCodec<? super B, P1> c1, Function<C, P1> g1, StreamCodec<? super B, P2> c2, Function<C, P2> g2, StreamCodec<? super B, P3> c3, Function<C, P3> g3, Function3<P1, P2, P3, C> make) {
        return of((out, value) -> { c1.encode(out, g1.apply(value)); c2.encode(out, g2.apply(value)); c3.encode(out, g3.apply(value)); }, in -> make.apply(c1.decode(in), c2.decode(in), c3.decode(in)));
    }

    static <B, C, P1, P2, P3, P4> StreamCodec<B, C> composite(StreamCodec<? super B, P1> c1, Function<C, P1> g1, StreamCodec<? super B, P2> c2, Function<C, P2> g2, StreamCodec<? super B, P3> c3, Function<C, P3> g3, StreamCodec<? super B, P4> c4, Function<C, P4> g4, Function4<P1, P2, P3, P4, C> make) {
        return of((out, value) -> { c1.encode(out, g1.apply(value)); c2.encode(out, g2.apply(value)); c3.encode(out, g3.apply(value)); c4.encode(out, g4.apply(value)); }, in -> make.apply(c1.decode(in), c2.decode(in), c3.decode(in), c4.decode(in)));
    }

    static <B, C, P1, P2, P3, P4, P5> StreamCodec<B, C> composite(StreamCodec<? super B, P1> c1, Function<C, P1> g1, StreamCodec<? super B, P2> c2, Function<C, P2> g2, StreamCodec<? super B, P3> c3, Function<C, P3> g3, StreamCodec<? super B, P4> c4, Function<C, P4> g4, StreamCodec<? super B, P5> c5, Function<C, P5> g5, Function5<P1, P2, P3, P4, P5, C> make) {
        return of((out, value) -> { c1.encode(out, g1.apply(value)); c2.encode(out, g2.apply(value)); c3.encode(out, g3.apply(value)); c4.encode(out, g4.apply(value)); c5.encode(out, g5.apply(value)); }, in -> make.apply(c1.decode(in), c2.decode(in), c3.decode(in), c4.decode(in), c5.decode(in)));
    }

    static <B, C, P1, P2, P3, P4, P5, P6> StreamCodec<B, C> composite(StreamCodec<? super B, P1> c1, Function<C, P1> g1, StreamCodec<? super B, P2> c2, Function<C, P2> g2, StreamCodec<? super B, P3> c3, Function<C, P3> g3, StreamCodec<? super B, P4> c4, Function<C, P4> g4, StreamCodec<? super B, P5> c5, Function<C, P5> g5, StreamCodec<? super B, P6> c6, Function<C, P6> g6, Function6<P1, P2, P3, P4, P5, P6, C> make) {
        return of((out, value) -> { c1.encode(out, g1.apply(value)); c2.encode(out, g2.apply(value)); c3.encode(out, g3.apply(value)); c4.encode(out, g4.apply(value)); c5.encode(out, g5.apply(value)); c6.encode(out, g6.apply(value)); }, in -> make.apply(c1.decode(in), c2.decode(in), c3.decode(in), c4.decode(in), c5.decode(in), c6.decode(in)));
    }
}
