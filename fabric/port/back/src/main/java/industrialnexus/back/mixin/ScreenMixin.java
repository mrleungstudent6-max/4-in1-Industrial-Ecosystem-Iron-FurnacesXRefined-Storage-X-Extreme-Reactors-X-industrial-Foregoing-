package industrialnexus.back.mixin;

import industrialnexus.back.Ported;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Newer screens do not draw their background themselves. */
@Mixin(Screen.class)
public abstract class ScreenMixin {
    @Inject(method = "render", at = @At("HEAD"))
    private void nexus$background(GuiGraphics graphics, int x, int y, float tick, CallbackInfo info) {
        if (this instanceof Ported && !((Object) this instanceof AbstractContainerScreen<?>)) ((Screen) (Object) this).renderBackground(graphics);
    }
}
