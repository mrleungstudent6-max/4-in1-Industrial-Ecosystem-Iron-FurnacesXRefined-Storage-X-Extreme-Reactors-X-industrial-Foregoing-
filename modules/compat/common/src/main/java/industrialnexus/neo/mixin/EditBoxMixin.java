package industrialnexus.neo.mixin;

import industrialnexus.neo.ext.IEditBoxExt;
import java.util.function.Predicate;
import net.minecraft.client.gui.components.EditBox;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EditBox.class)
public abstract class EditBoxMixin implements IEditBoxExt {
    @Shadow
    private String value;
    @Shadow
    private int cursorPos;
    @Unique
    private Predicate<String> nexus$filter;
    @Unique
    private String nexus$last;

    @Shadow
    public abstract void moveCursorTo(int pos, boolean select);

    @Override
    public void setFilter(Predicate<String> filter) {
        nexus$filter = filter;
        nexus$last = value;
    }

    /** Puts the text back that was there before. */
    @Inject(method = "onValueChange", at = @At("HEAD"), cancellable = true)
    private void nexus$filter(String text, CallbackInfo info) {
        if (nexus$filter == null) return;
        if (nexus$filter.test(value)) {
            nexus$last = value;
            return;
        }
        value = nexus$last;
        moveCursorTo(Math.min(cursorPos, value.length()), false);
        info.cancel();
    }
}
