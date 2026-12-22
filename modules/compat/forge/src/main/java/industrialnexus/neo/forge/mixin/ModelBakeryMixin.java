package industrialnexus.neo.forge.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import industrialnexus.neo.forge.client.ExtraModels;
import java.util.concurrent.CompletableFuture;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelBakery;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ModelBakery.class)
public abstract class ModelBakeryMixin {
    @Inject(method = "bakeModels", at = @At("RETURN"))
    private void nexus$bake(CallbackInfoReturnable<CompletableFuture<ModelBakery.BakingResult>> info, @Local(name = "baker") ModelBakery.ModelBakerImpl baker) { ExtraModels.bake(baker); }
}
