package industrialnexus.back.of;

import industrialnexus.back.ReloadableServerRegistries$Holder;
import net.minecraft.server.MinecraftServer;

public final class MinecraftServer_ {
    private MinecraftServer_() {}

    public static ReloadableServerRegistries$Holder reloadableRegistries(MinecraftServer server) { return new ReloadableServerRegistries$Holder(server); }
}
