package industrialnexus.neo.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import industrialnexus.neo.ext.client.ClientHooks;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelRenderer.class)
public abstract class LevelRendererMixin {
    // Forge adds a parameter to this method, so the others are looked up by type.
    @Inject(method = "renderBlockOutline", at = @At("HEAD"), cancellable = true)
    private void nexus$outline(CallbackInfo info, @Local(argsOnly = true) Camera camera, @Local(argsOnly = true) MultiBufferSource.BufferSource buffers,
                               @Local(argsOnly = true) PoseStack pose, @Local(argsOnly = true) boolean translucent) {
        if (ClientHooks.renderOutline((LevelRenderer) (Object) this, camera, pose, buffers, translucent)) info.cancel();
    }
}
