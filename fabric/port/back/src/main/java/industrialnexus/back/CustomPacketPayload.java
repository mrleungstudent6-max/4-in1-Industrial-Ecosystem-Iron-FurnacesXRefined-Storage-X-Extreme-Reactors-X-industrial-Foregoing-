package industrialnexus.back;

import net.minecraft.resources.ResourceLocation;

public interface CustomPacketPayload {
    Type<? extends CustomPacketPayload> type();

    record Type<T extends CustomPacketPayload>(ResourceLocation id) {}

    record TypeAndCodec<B, T extends CustomPacketPayload>(Type<T> type, StreamCodec<B, T> codec) {}
}
