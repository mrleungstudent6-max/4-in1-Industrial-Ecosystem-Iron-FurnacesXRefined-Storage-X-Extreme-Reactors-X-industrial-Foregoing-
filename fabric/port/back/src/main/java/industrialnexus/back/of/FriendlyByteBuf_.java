package industrialnexus.back.of;

import net.minecraft.network.FriendlyByteBuf;

/** The same methods, but a buffer of another type came out. */
public final class FriendlyByteBuf_ {
    private FriendlyByteBuf_() {}

    public static FriendlyByteBuf readBytes(FriendlyByteBuf buf, byte[] into) { buf.readBytes(into); return buf; }

    public static FriendlyByteBuf writeBoolean(FriendlyByteBuf buf, boolean value) { buf.writeBoolean(value); return buf; }

    public static FriendlyByteBuf writeByte(FriendlyByteBuf buf, int value) { buf.writeByte(value); return buf; }

    public static FriendlyByteBuf writeBytes(FriendlyByteBuf buf, byte[] value) { buf.writeBytes(value); return buf; }

    public static FriendlyByteBuf writeChar(FriendlyByteBuf buf, int value) { buf.writeChar(value); return buf; }

    public static FriendlyByteBuf writeDouble(FriendlyByteBuf buf, double value) { buf.writeDouble(value); return buf; }

    public static FriendlyByteBuf writeFloat(FriendlyByteBuf buf, float value) { buf.writeFloat(value); return buf; }

    public static FriendlyByteBuf writeInt(FriendlyByteBuf buf, int value) { buf.writeInt(value); return buf; }

    public static FriendlyByteBuf writeLong(FriendlyByteBuf buf, long value) { buf.writeLong(value); return buf; }

    public static FriendlyByteBuf writeShort(FriendlyByteBuf buf, int value) { buf.writeShort(value); return buf; }
}
