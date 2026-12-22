package industrialnexus.neo.neoforge.server;

import net.minecraft.server.MinecraftServer;
import org.jspecify.annotations.Nullable;

public final class ServerLifecycleHooks {
    private static volatile @Nullable MinecraftServer server;

    private ServerLifecycleHooks() {}

    public static @Nullable MinecraftServer getCurrentServer() { return server; }

    public static void setCurrentServer(@Nullable MinecraftServer current) { server = current; }
}
