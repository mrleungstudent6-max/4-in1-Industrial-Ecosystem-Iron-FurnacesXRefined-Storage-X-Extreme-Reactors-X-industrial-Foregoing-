package industrialnexus.back.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import industrialnexus.back.Ported;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractContainerScreen.class)
public abstract class AbstractContainerScreenMixin {
    @Inject(method = "render", at = @At("HEAD"))
    private void nexus$background(PoseStack pose, int x, int y, float tick, CallbackInfo info) { if (this instanceof Ported) ((Screen) (Object) this).renderBackground(pose); }
}
