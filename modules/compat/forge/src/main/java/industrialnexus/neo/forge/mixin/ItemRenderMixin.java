package industrialnexus.neo.forge.mixin;

import industrialnexus.neo.forge.client.Looks;
import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** NeoForge has an event for what Forge asks an item while it is made. */
@Mixin(Item.class)
public abstract class ItemRenderMixin {
    @Inject(method = "getRenderPropertiesInternal", at = @At("HEAD"), cancellable = true, remap = false)
    private void nexus$look(CallbackInfoReturnable<Object> info) {
        Object look = Looks.ITEMS.get((Item) (Object) this);
        if (look != null) info.setReturnValue(look);
    }
}
