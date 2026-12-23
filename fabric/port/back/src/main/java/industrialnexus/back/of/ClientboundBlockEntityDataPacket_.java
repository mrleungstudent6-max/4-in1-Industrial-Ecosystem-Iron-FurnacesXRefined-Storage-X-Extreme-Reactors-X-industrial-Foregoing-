package industrialnexus.back.of;

import industrialnexus.back.Back;
import industrialnexus.back.ByteBufCodecs;
import industrialnexus.back.StreamCodec;
import java.util.function.BiFunction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.entity.BlockEntity;

@SuppressWarnings({"unchecked", "rawtypes"})
public final class ClientboundBlockEntityDataPacket_ {
    public static final StreamCodec STREAM_CODEC = ByteBufCodecs.<Object, ClientboundBlockEntityDataPacket>simple((buf, value) -> value.write(buf), ClientboundBlockEntityDataPacket::new);

    private ClientboundBlockEntityDataPacket_() {}

    public static ClientboundBlockEntityDataPacket create(BlockEntity entity, BiFunction reader) { return ClientboundBlockEntityDataPacket.create(entity, e -> (CompoundTag) reader.apply(e, e.getLevel() == null ? Back.registries() : e.getLevel().registryAccess())); }
}
