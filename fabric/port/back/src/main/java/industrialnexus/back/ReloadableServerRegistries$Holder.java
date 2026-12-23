package industrialnexus.back;

import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.storage.loot.LootTable;

public record ReloadableServerRegistries$Holder(MinecraftServer server) {
    public LootTable getLootTable(ResourceKey<LootTable> key) { return server.getLootData().getLootTable(key.location()); }
}
