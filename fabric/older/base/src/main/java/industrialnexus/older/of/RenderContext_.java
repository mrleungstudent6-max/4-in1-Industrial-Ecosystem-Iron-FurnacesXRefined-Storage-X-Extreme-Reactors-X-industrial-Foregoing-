package industrialnexus.older.of;

import net.fabricmc.fabric.api.renderer.v1.render.RenderContext;
import net.minecraft.core.Direction;
import org.jetbrains.annotations.Nullable;

public final class RenderContext_ {
    private RenderContext_() {}

    /** The renderer leaves out what nobody can see itself. */
    public static boolean isFaceCulled(RenderContext context, @Nullable Direction side) { return false; }
}
