// Modified for Industrial Nexus (2026-12): changed for Minecraft 1.21.10.
package industrialnexus.core.fabric.mixin;

import industrialnexus.core.fabric.Modules;
import net.fabricmc.fabric.impl.resource.loader.ModNioResourcePack;
import net.fabricmc.loader.api.ModContainer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** A module that is switched off has no assets and data. Fabric already allows that a mod has none. */
@Mixin(ModNioResourcePack.class)
public abstract class ModNioPackResourcesMixin {
    @Inject(method = "create", at = @At("HEAD"), cancellable = true)
    private static void nexus$off(CallbackInfoReturnable<ModNioResourcePack> info, @com.llamalad7.mixinextras.sugar.Local(argsOnly = true) ModContainer mod) {
        if (Modules.isOff(mod.getMetadata().getId())) info.setReturnValue(null);
    }
}
