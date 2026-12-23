package industrialnexus.back;

import net.minecraft.server.MinecraftServer;

@FunctionalInterface
public interface ServerConfigurationConnectionEvents$Configure { void onSendConfiguration(ServerConfigurationPacketListenerImpl listener, MinecraftServer server); }
