package industrialnexus.neo.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import industrialnexus.neo.fml.ModLoader;
import industrialnexus.neo.neoforge.client.event.ModelEvent;
import java.util.concurrent.CompletableFuture;
import net.minecraft.client.resources.model.ModelBakery;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ModelBakery.class)
public abstract class ModelBakeryMixin {
    @ModifyReturnValue(method = "bakeModels", at = @At("RETURN"))
    private CompletableFuture<ModelBakery.BakingResult> nexus$baked(CompletableFuture<ModelBakery.BakingResult> future) {
        return future.thenApply(result -> ModLoader.post(new ModelEvent.ModifyBakingResult(result)).getBakingResult());
    }
}
