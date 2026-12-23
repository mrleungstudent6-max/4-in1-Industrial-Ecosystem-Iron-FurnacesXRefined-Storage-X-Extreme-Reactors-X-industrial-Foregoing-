package industrialnexus.back.of;

import industrialnexus.back.LootTables;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.ServerLevelAccessor;
import org.jetbrains.annotations.Nullable;

public final class Mob_ {
    private Mob_() {}

    public static void dropCustomDeathLoot(Mob mob, ServerLevel level, DamageSource source, boolean byPlayer) { mob.dropCustomDeathLoot(source, source.getEntity() instanceof LivingEntity killer ? EnchantmentHelper.getMobLooting(killer) : 0, byPlayer); }

    public static @Nullable SpawnGroupData finalizeSpawn(Mob mob, ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType type, @Nullable SpawnGroupData data) { return mob.finalizeSpawn(level, difficulty, type, data, null); }

    public static int getExperienceReward(Mob mob, ServerLevel level, @Nullable Entity killer) { return mob.getExperienceReward(); }

    public static ResourceKey getLootTable(Mob mob) { return LootTables.key(mob.getLootTable()); }
}
