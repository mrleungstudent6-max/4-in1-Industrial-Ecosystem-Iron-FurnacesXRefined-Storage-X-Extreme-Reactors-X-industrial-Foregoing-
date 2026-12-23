package industrialnexus.back.of;

import industrialnexus.back.ByteBufCodecs;
import industrialnexus.back.StreamCodec;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.FriendlyByteBuf;

public final class GlobalPos_ {
    public static final StreamCodec<Object, GlobalPos> STREAM_CODEC = ByteBufCodecs.simple(FriendlyByteBuf::writeGlobalPos, FriendlyByteBuf::readGlobalPos);

    private GlobalPos_() {}
}
