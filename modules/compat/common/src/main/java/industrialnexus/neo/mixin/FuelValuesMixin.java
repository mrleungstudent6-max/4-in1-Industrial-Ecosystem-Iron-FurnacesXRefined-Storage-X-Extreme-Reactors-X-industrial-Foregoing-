package industrialnexus.neo.mixin;

import industrialnexus.neo.ext.IItemExt;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.FuelValues;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Items that say themselves how long they burn. */
@Mixin(FuelValues.class)
public abstract class FuelValuesMixin {
    @Inject(method = "isFuel", at = @At("HEAD"), cancellable = true)
    private void nexus$isFuel(ItemStack stack, CallbackInfoReturnable<Boolean> info) {
        int time = nexus$time(stack);
        if (time >= 0) info.setReturnValue(time > 0);
    }

    @Inject(method = "burnDuration", at = @At("HEAD"), cancellable = true)
    private void nexus$burnDuration(ItemStack stack, CallbackInfoReturnable<Integer> info) {
        int time = nexus$time(stack);
        if (time >= 0) info.setReturnValue(time);
    }

    private int nexus$time(ItemStack stack) { return stack.isEmpty() ? -1 : ((IItemExt) stack.getItem()).getBurnTime(stack, null, (FuelValues) (Object) this); }
}
