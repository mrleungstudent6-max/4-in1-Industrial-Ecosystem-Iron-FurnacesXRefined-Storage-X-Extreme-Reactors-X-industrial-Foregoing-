package industrialnexus.older.of;

import industrialnexus.older.LootDataManager;
import net.minecraft.server.MinecraftServer;

public final class MinecraftServer_ {
    private MinecraftServer_() {}

    public static LootDataManager getLootData(MinecraftServer server) { return new LootDataManager(server); }
}
