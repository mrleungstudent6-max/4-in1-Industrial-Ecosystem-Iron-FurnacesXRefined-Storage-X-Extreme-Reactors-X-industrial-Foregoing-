package industrialnexus.back.of;

import industrialnexus.back.TickRateManager;
import net.minecraft.server.level.ServerLevel;

public final class ServerLevel_ {
    private ServerLevel_() {}

    public static TickRateManager tickRateManager(ServerLevel level) { return TickRateManager.INSTANCE; }
}
