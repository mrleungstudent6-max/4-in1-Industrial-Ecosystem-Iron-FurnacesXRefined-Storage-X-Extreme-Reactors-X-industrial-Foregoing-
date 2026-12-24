package industrialnexus.older.of;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import net.minecraft.network.FriendlyByteBuf;

public final class FriendlyByteBuf_ {
    private static final int LONGEST = 1 << 18;

    private FriendlyByteBuf_() {}

    @SuppressWarnings("unchecked")
    public static Object readJsonWithCodec(FriendlyByteBuf buffer, Codec codec) {
        JsonElement json = JsonParser.parseString(buffer.readUtf(LONGEST));
        return codec.parse(JsonOps.INSTANCE, json).getOrThrow(false, x -> {});
    }

    @SuppressWarnings("unchecked")
    public static void writeJsonWithCodec(FriendlyByteBuf buffer, Codec codec, Object value) {
        buffer.writeUtf(codec.encodeStart(JsonOps.INSTANCE, value).getOrThrow(false, x -> {}).toString(), LONGEST);
    }
}
