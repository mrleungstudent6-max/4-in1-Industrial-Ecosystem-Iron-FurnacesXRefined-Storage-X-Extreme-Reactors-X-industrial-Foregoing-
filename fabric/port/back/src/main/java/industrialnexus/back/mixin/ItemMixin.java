package industrialnexus.back.mixin;

import industrialnexus.back.DefaultComponents;
import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Item.class)
public abstract class ItemMixin {
    @Inject(method = "<init>", at = @At("TAIL"))
    private void nexus$components(Item.Properties properties, CallbackInfo info) { DefaultComponents.make((Item) (Object) this, properties); }
}
