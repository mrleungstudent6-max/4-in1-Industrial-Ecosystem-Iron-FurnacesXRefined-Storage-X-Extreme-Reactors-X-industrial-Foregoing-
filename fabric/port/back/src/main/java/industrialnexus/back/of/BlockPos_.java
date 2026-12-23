package industrialnexus.back.of;

import industrialnexus.back.ByteBufCodecs;
import industrialnexus.back.StreamCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;

public final class BlockPos_ {
    public static final StreamCodec<Object, BlockPos> STREAM_CODEC = ByteBufCodecs.simple(FriendlyByteBuf::writeBlockPos, FriendlyByteBuf::readBlockPos);

    private BlockPos_() {}
}
