package industrialnexus.neo.neoforge.attachment;

import com.mojang.serialization.Codec;
import industrialnexus.neo.neoforge.common.util.INBTSerializable;
import java.util.function.Supplier;
import net.minecraft.nbt.Tag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import org.jetbrains.annotations.Nullable;

/** Something that a bundled mod keeps on an entity. It is gone when a player dies. */
public final class AttachmentType<T> {
    public final Supplier<T> initial;
    /** How it is saved. Without this it is either saved by itself or not at all. */
    public final @Nullable Codec<T> codec;
    /** How the players who see the entity get it, or null if they do not. */
    public final @Nullable StreamCodec<? super RegistryFriendlyByteBuf, T> sync;

    private AttachmentType(Supplier<T> initial, @Nullable Codec<T> codec, @Nullable StreamCodec<? super RegistryFriendlyByteBuf, T> sync) {
        this.initial = initial;
        this.codec = codec;
        this.sync = sync;
    }

    public static <S extends Tag, T extends INBTSerializable<S>> Builder<T> serializable(Supplier<T> initial) { return new Builder<>(initial, null, null); }

    public static <T> Builder<T> builder(Supplier<T> initial) { return new Builder<>(initial, null, null); }

    public record Builder<T>(Supplier<T> initial, @Nullable Codec<T> codec, @Nullable StreamCodec<? super RegistryFriendlyByteBuf, T> sync) {
        public Builder<T> serialize(Codec<T> codec) { return new Builder<>(initial, codec, sync); }

        public Builder<T> sync(StreamCodec<? super RegistryFriendlyByteBuf, T> sync) { return new Builder<>(initial, codec, sync); }

        public AttachmentType<T> build() { return new AttachmentType<>(initial, codec, sync); }
    }
}
