package industrialnexus.neo.ext;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

public interface IScreenExt {
    default Minecraft getMinecraft() { return ((Screen) this).minecraft; }
}
