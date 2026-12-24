package industrialnexus.oldest.of;

import net.minecraft.core.GlobalPos;
import net.minecraft.core.IdMap;
import net.minecraft.core.Registry;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceKey;

public final class FriendlyByteBuf_ {
    private FriendlyByteBuf_() {}

    public static void writeId(FriendlyByteBuf buffer, IdMap map, Object value) { buffer.writeVarInt(map.getId(value)); }

    public static Object readById(FriendlyByteBuf buffer, IdMap map) { return map.byId(buffer.readVarInt()); }

    public static void writeGlobalPos(FriendlyByteBuf buffer, GlobalPos pos) {
        buffer.writeResourceLocation(pos.dimension().location());
        buffer.writeBlockPos(pos.pos());
    }

    public static GlobalPos readGlobalPos(FriendlyByteBuf buffer) { return GlobalPos.of(ResourceKey.create(Registry.DIMENSION_REGISTRY, buffer.readResourceLocation()), buffer.readBlockPos()); }
}
