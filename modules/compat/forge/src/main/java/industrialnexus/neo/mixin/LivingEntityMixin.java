package industrialnexus.neo.mixin;

import industrialnexus.neo.neoforge.common.NeoForge;
import industrialnexus.neo.neoforge.event.entity.living.LivingDeathEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
    @org.spongepowered.asm.mixin.Shadow
    protected boolean dead;

    @Inject(method = "die", at = @At("HEAD"), cancellable = true)
    private void nexus$die(DamageSource source, CallbackInfo info) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (!self.isRemoved() && !dead && NeoForge.EVENT_BUS.post(new LivingDeathEvent(self, source)).isCanceled()) info.cancel();
    }
}
