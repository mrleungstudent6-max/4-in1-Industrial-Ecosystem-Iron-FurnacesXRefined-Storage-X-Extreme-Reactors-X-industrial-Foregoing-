package industrialnexus.back;

import com.mojang.serialization.Codec;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ExtraCodecs;

public final class ComponentSerialization {
    public static final Codec<Component> CODEC = ExtraCodecs.COMPONENT;
    public static final StreamCodec<Object, Component> STREAM_CODEC = ByteBufCodecs.simple(FriendlyByteBuf::writeComponent, FriendlyByteBuf::readComponent);

    private ComponentSerialization() {}
}
