package industrialnexus.neo.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import industrialnexus.neo.neoforge.client.event.RenderPlayerEvent;
import industrialnexus.neo.neoforge.common.NeoForge;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerRenderer.class)
public abstract class PlayerRendererMixin {
    @Inject(method = "render(Lnet/minecraft/client/player/AbstractClientPlayer;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V", at = @At("HEAD"), cancellable = true)
    private void nexus$render(AbstractClientPlayer player, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, CallbackInfo info) {
        if (NeoForge.EVENT_BUS.post(new RenderPlayerEvent.Pre(player, (PlayerRenderer) (Object) this, partialTick, pose, buffers, light)).isCanceled()) info.cancel();
    }
}
