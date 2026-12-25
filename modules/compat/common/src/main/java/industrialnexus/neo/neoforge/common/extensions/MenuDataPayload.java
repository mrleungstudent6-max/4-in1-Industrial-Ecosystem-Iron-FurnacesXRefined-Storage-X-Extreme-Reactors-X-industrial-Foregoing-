package industrialnexus.neo.neoforge.common.extensions;

import io.netty.buffer.Unpooled;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.inventory.AbstractContainerMenu;

public record MenuDataPayload(int containerId, byte[] data) implements CustomPacketPayload {
    public static final Type<MenuDataPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("industrialnexus", "menu_data"));
    public static final StreamCodec<RegistryFriendlyByteBuf, MenuDataPayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, MenuDataPayload::containerId, ByteBufCodecs.BYTE_ARRAY, MenuDataPayload::data, MenuDataPayload::new);

    public static MenuDataPayload of(ServerPlayer player, MenuProvider provider, AbstractContainerMenu menu) {
        RegistryFriendlyByteBuf buffer = new RegistryFriendlyByteBuf(Unpooled.buffer(), player.registryAccess());
        try {
            provider.writeClientSideData(player, menu, buffer);
            byte[] data = new byte[buffer.readableBytes()];
            buffer.readBytes(data);
            return new MenuDataPayload(menu.containerId, data);
        } finally {
            buffer.release();
        }
    }

    @Override
    public Type<MenuDataPayload> type() { return TYPE; }
}
