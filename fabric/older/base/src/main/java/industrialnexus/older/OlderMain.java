package industrialnexus.older;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.core.RegistryAccess;
import net.minecraft.server.MinecraftServer;
import org.jetbrains.annotations.Nullable;

public final class OlderMain implements ModInitializer {
    private static @Nullable MinecraftServer server;

    @Override
    public void onInitialize() {
        ServerLifecycleEvents.SERVER_STARTING.register(starting -> server = starting);
        ServerLifecycleEvents.SERVER_STOPPED.register(stopped -> server = null);
        Older.registries = OlderMain::registries;
    }

    static @Nullable RegistryAccess registries() {
        MinecraftServer running = server;
        return running == null ? null : running.registryAccess();
    }
}
