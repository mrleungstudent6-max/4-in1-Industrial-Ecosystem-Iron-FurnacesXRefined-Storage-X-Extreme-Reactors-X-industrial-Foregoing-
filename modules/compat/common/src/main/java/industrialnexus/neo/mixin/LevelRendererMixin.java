package industrialnexus.neo.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import industrialnexus.neo.ext.client.ClientHooks;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelRenderer.class)
public abstract class LevelRendererMixin {
    @Inject(method = "submitBlockOutline", at = @At("HEAD"), cancellable = true)
    private void nexus$outline(PoseStack pose, SubmitNodeCollector collector, LevelRenderState state, CallbackInfo info) {
        if (state.blockOutlineRenderState != null && ClientHooks.submitOutline(pose, collector, state)) info.cancel();
    }
}
