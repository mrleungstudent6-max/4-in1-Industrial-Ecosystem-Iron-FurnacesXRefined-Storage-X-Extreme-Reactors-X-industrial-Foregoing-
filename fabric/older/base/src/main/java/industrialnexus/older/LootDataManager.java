package industrialnexus.older;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.storage.loot.LootTable;

public record LootDataManager(MinecraftServer server) {
    public LootTable getLootTable(ResourceLocation id) { return server.getLootTables().get(id); }
}
