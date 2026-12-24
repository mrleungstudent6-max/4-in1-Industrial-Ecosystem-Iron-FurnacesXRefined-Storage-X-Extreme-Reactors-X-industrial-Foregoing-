package industrialnexus.neo.neoforge.client.extensions.common;

import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;

public interface IClientFluidExtensions {
    /** The picture over the view of a player whose eyes are in the fluid. */
    default @Nullable Identifier getRenderOverlayTexture(Minecraft minecraft) { return null; }
}
