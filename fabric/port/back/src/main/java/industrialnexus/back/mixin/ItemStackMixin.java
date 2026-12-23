package industrialnexus.back.mixin;

import industrialnexus.back.ComponentsVerifier;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemStack.class)
public abstract class ItemStackMixin {
    @Inject(method = {"<init>(Lnet/minecraft/world/level/ItemLike;I)V", "<init>(Lnet/minecraft/nbt/CompoundTag;)V"}, at = @At("TAIL"))
    private void nexus$verify(CallbackInfo info) {
        ItemStack self = (ItemStack) (Object) this;
        if (self.getItem() instanceof ComponentsVerifier item) item.verifyComponentsAfterLoad(self);
    }
}
