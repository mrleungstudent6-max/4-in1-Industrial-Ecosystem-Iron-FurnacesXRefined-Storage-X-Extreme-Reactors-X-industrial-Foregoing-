package industrialnexus.older.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import industrialnexus.older.Hinted;
import industrialnexus.older.Tooltip;
import industrialnexus.older.Tooltips;
import net.minecraft.client.gui.components.AbstractWidget;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Widgets can have a tooltip in newer versions. */
@Mixin(AbstractWidget.class)
public abstract class AbstractWidgetMixin implements Hinted {
    @Shadow
    public boolean visible;
    @Unique
    private @Nullable Tooltip nexus$tooltip;

    @Override
    public void nexus$tooltip(@Nullable Tooltip tooltip) { nexus$tooltip = tooltip; }

    @Inject(method = "render", at = @At("TAIL"))
    private void nexus$hint(PoseStack pose, int x, int y, float tick, CallbackInfo info) {
        if (nexus$tooltip != null && visible && ((AbstractWidget) (Object) this).isHoveredOrFocused()) Tooltips.later(nexus$tooltip.lines());
    }
}
