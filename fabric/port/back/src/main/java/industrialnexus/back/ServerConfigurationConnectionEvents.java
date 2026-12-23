package industrialnexus.back;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.fabricmc.fabric.api.networking.v1.S2CPlayChannelEvents;

import net.minecraft.server.TickTask;

public final class ServerConfigurationConnectionEvents {
    public static final Event<ServerConfigurationConnectionEvents$Configure> CONFIGURE = EventFactory.createArrayBacked(ServerConfigurationConnectionEvents$Configure.class, all -> (listener, server) -> {
        for (ServerConfigurationConnectionEvents$Configure one : all) one.onSendConfiguration(listener, server);
    });

    /** A player's game says which packets it knows while the player comes, so this waits for the next tick. */
    static {
        S2CPlayChannelEvents.REGISTER.register((listener, sender, server, channels) -> {
            if (channels.stream().anyMatch(PayloadTypeRegistry.playS2C()::knows)) server.tell(new TickTask(server.getTickCount(), () -> CONFIGURE.invoker().onSendConfiguration(new ServerConfigurationPacketListenerImpl(listener.player), server)));
        });
    }

    private ServerConfigurationConnectionEvents() {}
}
