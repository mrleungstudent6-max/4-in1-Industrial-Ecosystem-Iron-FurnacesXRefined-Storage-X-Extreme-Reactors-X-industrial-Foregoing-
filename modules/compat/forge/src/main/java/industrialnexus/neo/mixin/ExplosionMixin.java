package industrialnexus.neo.mixin;

import org.spongepowered.asm.mixin.injection.Redirect;
import industrialnexus.neo.neoforge.common.NeoForge;
import industrialnexus.neo.neoforge.event.level.ExplosionKnockbackEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Explosion.class)
public abstract class ExplosionMixin {
    @Shadow
    @Final
    private Level level;

    @Redirect(method = "explode", require = 0, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;setDeltaMovement(Lnet/minecraft/world/phys/Vec3;)V"))
    private void nexus$push(Entity entity, Vec3 speed) {
        Vec3 push = speed.subtract(entity.getDeltaMovement());
        Vec3 changed = NeoForge.EVENT_BUS.post(new ExplosionKnockbackEvent(level, (Explosion) (Object) this, entity, push)).getKnockbackVelocity();
        entity.setDeltaMovement(changed == push ? speed : entity.getDeltaMovement().add(changed));
    }
}
