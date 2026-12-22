package industrialnexus.neo.forge.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import industrialnexus.neo.forge.client.ExtraModels;
import net.minecraft.client.resources.model.ModelDiscovery;
import net.minecraft.client.resources.model.ModelManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ModelManager.class)
public abstract class ModelManagerMixin {
    @Inject(method = "discoverModelDependencies", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/resources/model/ModelDiscovery;missingModel()Lnet/minecraft/client/resources/model/ResolvedModel;"))
    private static void nexus$roots(CallbackInfoReturnable<?> info, @Local ModelDiscovery result) { ExtraModels.discover(result::addRoot); }
}
