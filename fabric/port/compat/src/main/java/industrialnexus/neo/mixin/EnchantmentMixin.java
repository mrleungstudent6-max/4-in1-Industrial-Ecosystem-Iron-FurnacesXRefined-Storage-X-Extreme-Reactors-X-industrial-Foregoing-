package industrialnexus.neo.mixin;

import industrialnexus.neo.ext.IItemExt;
import industrialnexus.neo.ext.Overrides;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Items may decide themselves which enchantments fit. */
@Mixin(Enchantment.class)
public abstract class EnchantmentMixin {
    @Unique
    private static final Overrides NEXUS$ENCHANT = new Overrides(IItemExt.class, "supportsEnchantment", ItemStack.class, Holder.class);

    @Inject(method = "canEnchant", at = @At("HEAD"), cancellable = true)
    private void nexus$supports(ItemStack stack, CallbackInfoReturnable<Boolean> info) {
        if (NEXUS$ENCHANT.in(stack.getItem())) info.setReturnValue(((IItemExt) stack.getItem()).supportsEnchantment(stack, BuiltInRegistries.ENCHANTMENT.wrapAsHolder((Enchantment) (Object) this)));
    }
}
