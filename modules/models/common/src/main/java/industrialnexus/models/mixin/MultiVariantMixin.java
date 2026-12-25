package industrialnexus.models.mixin;

import industrialnexus.models.CustomUnbakedBlockStateModel;
import net.minecraft.client.renderer.block.model.MultiVariant;
import net.minecraft.client.renderer.block.model.Variant;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ResolvableModel;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(MultiVariant.class)
public abstract class MultiVariantMixin {
    @Shadow @Final private List<Variant> variants;

    @Inject(method = "resolveDependencies", at = @At("HEAD"), cancellable = true)
    private void nexus$resolve(ResolvableModel.Resolver resolver, CallbackInfo info) {
        if (!(variants instanceof CustomUnbakedBlockStateModel.Holder holder)) return;
        holder.resolve(resolver);
        info.cancel();
    }

    @Inject(method = "bake", at = @At("HEAD"), cancellable = true)
    private void nexus$bake(ModelBaker baker, CallbackInfoReturnable<BakedModel> info) {
        if (variants instanceof CustomUnbakedBlockStateModel.Holder holder) info.setReturnValue(holder.bake(baker));
    }
}
