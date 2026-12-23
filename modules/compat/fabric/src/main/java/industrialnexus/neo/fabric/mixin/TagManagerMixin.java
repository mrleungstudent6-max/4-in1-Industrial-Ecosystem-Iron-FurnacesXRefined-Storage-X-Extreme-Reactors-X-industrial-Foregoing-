package industrialnexus.neo.fabric.mixin;

import industrialnexus.neo.fabric.TagEmpty;
import java.util.concurrent.CompletableFuture;
import net.minecraft.tags.TagManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(TagManager.class)
public abstract class TagManagerMixin {
    @Inject(method = "reload", at = @At("HEAD"))
    private void nexus$tags(CallbackInfoReturnable<CompletableFuture<Void>> info) { TagEmpty.current = (TagManager) (Object) this; }
}
