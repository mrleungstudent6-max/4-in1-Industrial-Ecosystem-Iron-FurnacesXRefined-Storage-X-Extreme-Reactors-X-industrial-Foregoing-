package industrialnexus.neo.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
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

    @WrapOperation(method = "explode", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;setDeltaMovement(Lnet/minecraft/world/phys/Vec3;)V"))
    private void nexus$push(Entity entity, Vec3 speed, Operation<Void> original) {
        Vec3 push = speed.subtract(entity.getDeltaMovement());
        Vec3 changed = NeoForge.EVENT_BUS.post(new ExplosionKnockbackEvent(level, (Explosion) (Object) this, entity, push)).getKnockbackVelocity();
        original.call(entity, changed == push ? speed : entity.getDeltaMovement().add(changed));
    }
}
