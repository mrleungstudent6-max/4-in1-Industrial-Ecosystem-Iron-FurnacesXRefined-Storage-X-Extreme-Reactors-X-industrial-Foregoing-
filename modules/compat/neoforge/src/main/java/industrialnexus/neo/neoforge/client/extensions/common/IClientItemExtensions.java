package industrialnexus.neo.neoforge.client.extensions.common;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;

/** Only what the bundled mods use. */
public interface IClientItemExtensions {
    default BlockEntityWithoutLevelRenderer getCustomRenderer() { return Minecraft.getInstance().getItemRenderer().blockEntityRenderer; }
}
