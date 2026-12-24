package industrialnexus.older;

import net.minecraft.client.renderer.RenderType;

/** Newer versions have render types for screens. Nobody draws with these; they only say whether something lies over the rest. */
public final class GuiTypes {
    public static final RenderType GUI = RenderType.lines(), OVERLAY = RenderType.lightning();

    private GuiTypes() {}
}
