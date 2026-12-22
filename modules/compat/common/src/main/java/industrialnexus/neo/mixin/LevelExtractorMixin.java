package industrialnexus.neo.mixin;

import industrialnexus.neo.ext.client.ClientHooks;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.extract.LevelExtractor;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelExtractor.class)
public abstract class LevelExtractorMixin {
    @Inject(method = "extractBlockOutline", at = @At("TAIL"))
    private void nexus$outline(Camera camera, LevelRenderState state, CallbackInfo info) { ClientHooks.extractOutline(camera, state); }
}
