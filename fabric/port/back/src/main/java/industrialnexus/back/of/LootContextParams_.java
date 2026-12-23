package industrialnexus.back.of;

import net.minecraft.world.level.storage.loot.parameters.LootContextParam;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

public final class LootContextParams_ {
    public static final LootContextParam ATTACKING_ENTITY = LootContextParams.KILLER_ENTITY;
    public static final LootContextParam DIRECT_ATTACKING_ENTITY = LootContextParams.DIRECT_KILLER_ENTITY;

    private LootContextParams_() {}
}
