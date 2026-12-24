package industrialnexus.neo.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import industrialnexus.neo.ext.client.ClientHooks;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.state.LevelRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelRenderer.class)
public abstract class LevelRendererMixin {
    @Inject(method = "extractBlockOutline(Lnet/minecraft/client/Camera;Lnet/minecraft/client/renderer/state/LevelRenderState;Z)V", at = @At("TAIL"))
    private void nexus$extract(Camera camera, LevelRenderState state, boolean shown, CallbackInfo info) { ClientHooks.extractOutline(camera, state); }

    @Inject(method = "renderBlockOutline", at = @At("HEAD"), cancellable = true)
    private void nexus$outline(MultiBufferSource.BufferSource buffers, PoseStack pose, boolean translucent, LevelRenderState state, CallbackInfo info) {
        if (state.blockOutlineRenderState != null && state.blockOutlineRenderState.isTranslucent() == translucent && ClientHooks.renderOutline(pose, buffers, translucent, state)) info.cancel();
    }
}
