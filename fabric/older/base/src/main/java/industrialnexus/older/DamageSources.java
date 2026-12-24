package industrialnexus.older;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import org.jetbrains.annotations.Nullable;

public final class DamageSources {
    public static final DamageSources INSTANCE = new DamageSources();

    private DamageSources() {}

    public DamageSource arrow(AbstractArrow arrow, @Nullable Entity shooter) { return DamageSource.arrow(arrow, shooter); }

    public DamageSource trident(Entity trident, @Nullable Entity thrower) { return DamageSource.trident(trident, thrower); }

    public DamageSource explosion(@Nullable Entity what, @Nullable Entity who) { return DamageSource.explosion(who instanceof LivingEntity living ? living : null); }

    public DamageSource generic() { return DamageSource.GENERIC; }

    public DamageSource lava() { return DamageSource.LAVA; }

    public DamageSource playerAttack(Player player) { return DamageSource.playerAttack(player); }
}
