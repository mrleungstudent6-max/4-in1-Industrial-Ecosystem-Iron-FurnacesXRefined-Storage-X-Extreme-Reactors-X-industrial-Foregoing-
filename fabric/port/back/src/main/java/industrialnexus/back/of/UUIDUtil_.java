package industrialnexus.back.of;

import industrialnexus.back.ByteBufCodecs;
import industrialnexus.back.StreamCodec;
import java.util.UUID;
import net.minecraft.network.FriendlyByteBuf;

public final class UUIDUtil_ {
    public static final StreamCodec<Object, UUID> STREAM_CODEC = ByteBufCodecs.simple(FriendlyByteBuf::writeUUID, FriendlyByteBuf::readUUID);

    private UUIDUtil_() {}
}
