package industrialnexus.older.of;

import industrialnexus.older.DamageSources;
import industrialnexus.older.Level$ExplosionInteraction;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

public final class Level_ {
    private Level_() {}

    public static DamageSources damageSources(Level level) { return DamageSources.INSTANCE; }

    @SuppressWarnings("unchecked")
    public static HolderLookup holderLookup(Level level, ResourceKey key) { return HolderLookup.forRegistry(level.registryAccess().registryOrThrow(key)); }

    public static Explosion explode(Level level, @Nullable Entity who, @Nullable DamageSource source, @Nullable ExplosionDamageCalculator damage, double x, double y, double z, float size, boolean fire, Level$ExplosionInteraction kind) {
        boolean breaks = switch (kind) {
            case NONE -> false;
            case MOB -> level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING);
            case BLOCK, TNT -> true;
        };
        return level.explode(who, source, damage, x, y, z, size, fire, breaks ? Explosion.BlockInteraction.DESTROY : Explosion.BlockInteraction.NONE);
    }
}
