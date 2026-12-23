package industrialnexus.back;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.IntFunction;
import java.util.function.ToIntFunction;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;

@SuppressWarnings({"unchecked", "rawtypes"})
public interface ByteBufCodecs {
    StreamCodec<ByteBuf, Boolean> BOOL = simple(FriendlyByteBuf::writeBoolean, FriendlyByteBuf::readBoolean);
    StreamCodec<ByteBuf, Integer> INT = simple(FriendlyByteBuf::writeInt, FriendlyByteBuf::readInt);
    StreamCodec<ByteBuf, Integer> VAR_INT = simple(FriendlyByteBuf::writeVarInt, FriendlyByteBuf::readVarInt);
    StreamCodec<ByteBuf, Long> VAR_LONG = simple(FriendlyByteBuf::writeVarLong, FriendlyByteBuf::readVarLong);
    StreamCodec<ByteBuf, Double> DOUBLE = simple(FriendlyByteBuf::writeDouble, FriendlyByteBuf::readDouble);
    StreamCodec<ByteBuf, byte[]> BYTE_ARRAY = simple(FriendlyByteBuf::writeByteArray, FriendlyByteBuf::readByteArray);
    StreamCodec<ByteBuf, String> STRING_UTF8 = stringUtf8(Short.MAX_VALUE);
    StreamCodec<ByteBuf, CompoundTag> COMPOUND_TAG = simple(FriendlyByteBuf::writeNbt, FriendlyByteBuf::readNbt);
    StreamCodec<ByteBuf, CompoundTag> TRUSTED_COMPOUND_TAG = simple(FriendlyByteBuf::writeNbt, FriendlyByteBuf::readAnySizeNbt);

    static FriendlyByteBuf buf(Object buf) { return buf instanceof FriendlyByteBuf f ? f : new FriendlyByteBuf((ByteBuf) buf); }

    /** {@code B} may be any kind of buffer, as they are all the same in the end. */
    static <B, T> StreamCodec<B, T> simple(BiConsumer<FriendlyByteBuf, T> write, Function<FriendlyByteBuf, T> read) { return StreamCodec.of((out, value) -> write.accept(buf(out), value), in -> read.apply(buf(in))); }

    static StreamCodec<ByteBuf, String> stringUtf8(int length) { return simple((buf, value) -> buf.writeUtf(value, length), buf -> buf.readUtf(length)); }

    static StreamCodec idMapper(IntFunction byId, ToIntFunction toId) { return ByteBufCodecs.<ByteBuf, Object>simple((buf, value) -> buf.writeVarInt(toId.applyAsInt(value)), buf -> byId.apply(buf.readVarInt())); }

    static StreamCodec optional(StreamCodec codec) {
        return StreamCodec.<Object, Optional>of((out, value) -> {
            buf(out).writeBoolean(value.isPresent());
            if (value.isPresent()) codec.encode(out, value.get());
        }, in -> buf(in).readBoolean() ? Optional.of(codec.decode(in)) : Optional.empty());
    }

    static StreamCodec collection(IntFunction make, StreamCodec codec) {
        return StreamCodec.<Object, Collection>of((out, value) -> {
            buf(out).writeVarInt(value.size());
            for (Object o : value) codec.encode(out, o);
        }, in -> {
            int size = buf(in).readVarInt();
            Collection result = (Collection) make.apply(Math.min(size, 65536));
            for (int i = 0; i < size; i++) result.add(codec.decode(in));
            return result;
        });
    }

    static StreamCodec.CodecOperation collection(IntFunction make) { return codec -> collection(make, codec); }

    static StreamCodec map(IntFunction make, StreamCodec keys, StreamCodec values) {
        return StreamCodec.<Object, Map<?, ?>>of((out, value) -> {
            buf(out).writeVarInt(value.size());
            value.forEach((k, v) -> { keys.encode(out, k); values.encode(out, v); });
        }, in -> {
            int size = buf(in).readVarInt();
            Map result = (Map) make.apply(Math.min(size, 65536));
            for (int i = 0; i < size; i++) result.put(keys.decode(in), values.decode(in));
            return result;
        });
    }

    static StreamCodec fromCodecWithRegistries(Codec codec) {
        return ByteBufCodecs.<Object, Object>simple((buf, value) -> {
            CompoundTag root = new CompoundTag();
            root.put("v", (Tag) Back.orThrow(codec.encodeStart(RegistryOps.create(NbtOps.INSTANCE, Back.registries()), value)));
            buf.writeNbt(root);
        }, buf -> Back.orThrow(codec.parse(RegistryOps.create(NbtOps.INSTANCE, Back.registries()), buf.readAnySizeNbt().get("v"))));
    }

    private static Registry known(ResourceKey key) { return Back.registries().registryOrThrow(key); }

    static StreamCodec registry(ResourceKey key) { return ByteBufCodecs.<Object, Object>simple((buf, value) -> buf.writeVarInt(known(key).getId(value)), buf -> known(key).byIdOrThrow(buf.readVarInt())); }

    static StreamCodec holderRegistry(ResourceKey key) { return ByteBufCodecs.<Object, Holder>simple((buf, value) -> buf.writeVarInt(known(key).getId(value.value())), buf -> known(key).wrapAsHolder(known(key).byIdOrThrow(buf.readVarInt()))); }
}
