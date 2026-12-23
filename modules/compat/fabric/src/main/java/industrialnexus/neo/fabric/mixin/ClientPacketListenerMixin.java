package industrialnexus.neo.fabric.mixin;

import industrialnexus.neo.ext.IBlockEntityExt;
import industrialnexus.neo.ext.Overrides;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
public abstract class ClientPacketListenerMixin {
    @Unique
    private static final Overrides NEXUS$DATA = new Overrides(IBlockEntityExt.class, "onDataPacket", Connection.class, ClientboundBlockEntityDataPacket.class, HolderLookup.Provider.class);
    @Shadow
    private ClientLevel level;

    /** Block entities of the bundled mods may want to read update packets themselves. */
    @Inject(method = "handleBlockEntityData", at = @At(value = "INVOKE", target = "Lnet/minecraft/network/protocol/PacketUtils;ensureRunningOnSameThread(Lnet/minecraft/network/protocol/Packet;Lnet/minecraft/network/PacketListener;Lnet/minecraft/util/thread/BlockableEventLoop;)V", shift = At.Shift.AFTER), cancellable = true)
    private void nexus$data(ClientboundBlockEntityDataPacket packet, CallbackInfo info) {
        var entity = level.getBlockEntity(packet.getPos());
        if (entity == null || entity.getType() != packet.getType() || !NEXUS$DATA.in(entity)) return;
        ClientPacketListener self = (ClientPacketListener) (Object) this;
        entity.onDataPacket(self.getConnection(), packet, self.registryAccess());
        info.cancel();
    }
}
