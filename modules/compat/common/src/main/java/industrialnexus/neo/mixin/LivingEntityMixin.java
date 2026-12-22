package industrialnexus.neo.mixin;

import industrialnexus.neo.neoforge.common.NeoForge;
import industrialnexus.neo.neoforge.event.entity.living.LivingDeathEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.SwingAnimation;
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

    @Inject(method = "swing(Lnet/minecraft/world/InteractionHand;Lnet/minecraft/world/item/component/SwingAnimation;Z)Z", at = @At("HEAD"), cancellable = true)
    private void nexus$swing(InteractionHand hand, SwingAnimation animation, boolean self, CallbackInfoReturnable<Boolean> info) {
        ItemStack stack = ((LivingEntity) (Object) this).getItemInHand(hand);
        if (!stack.isEmpty() && stack.getItem().onEntitySwing(stack, (LivingEntity) (Object) this, hand)) info.setReturnValue(true);
    }
}
