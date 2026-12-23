package industrialnexus.back.of;

import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.core.RegistryAccess;

public final class ClientPacketListener_ {
    private ClientPacketListener_() {}

    public static RegistryAccess.Frozen registryAccess(ClientPacketListener listener) { return listener.registryAccess() instanceof RegistryAccess.Frozen frozen ? frozen : listener.registryAccess().freeze(); }
}
