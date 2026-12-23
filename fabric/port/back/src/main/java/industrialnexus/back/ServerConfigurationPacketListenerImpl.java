package industrialnexus.back;

import net.minecraft.server.level.ServerPlayer;

/** A player who has just come. */
public record ServerConfigurationPacketListenerImpl(ServerPlayer player) {}
