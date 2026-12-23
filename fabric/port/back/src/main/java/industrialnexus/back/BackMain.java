package industrialnexus.back;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;

public final class BackMain implements ModInitializer {
    @Override
    public void onInitialize() {
        Components.init();
        CopyName.init();
        ServerLifecycleEvents.SERVER_STARTING.register(server -> Back.server = server);
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> Back.server = null);
    }
}
