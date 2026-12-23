package industrialnexus.back;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.loot.LootTable;

/** Loot tables are not in a registry here, but may have keys. */
public final class LootTables {
    public static final ResourceKey<Registry<LootTable>> REGISTRY = ResourceKey.createRegistryKey(new ResourceLocation("loot_table"));

    private LootTables() {}

    public static ResourceKey<LootTable> key(ResourceLocation id) { return ResourceKey.create(REGISTRY, id); }
}
