package industrialnexus.older.of;

import industrialnexus.older.GuiTypes;
import net.minecraft.client.renderer.RenderType;

public final class RenderType_ {
    private RenderType_() {}

    public static RenderType gui() { return GuiTypes.GUI; }

    public static RenderType guiOverlay() { return GuiTypes.OVERLAY; }
}
