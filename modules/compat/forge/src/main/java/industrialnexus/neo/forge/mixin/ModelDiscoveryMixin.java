package industrialnexus.neo.forge.mixin;

import industrialnexus.neo.forge.client.ExtraModels;
import net.minecraft.client.resources.model.ModelDiscovery;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ModelDiscovery.class)
public abstract class ModelDiscoveryMixin {
    @Shadow
    private void registerTopModel(ModelResourceLocation id, UnbakedModel model) {}

    @Inject(method = "registerStandardModels", at = @At("TAIL"))
    private void nexus$roots(CallbackInfo info) {
        registerTopModel(ModelResourceLocation.inventory(ResourceLocation.fromNamespaceAndPath("industrialnexus", "extra")), ExtraModels.discover());
    }
}
