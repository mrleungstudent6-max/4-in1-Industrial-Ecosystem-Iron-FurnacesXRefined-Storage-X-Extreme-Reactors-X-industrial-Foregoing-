package industrialnexus.oldest.of;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

public final class Screen_ {
    private Screen_() {}

    public static void rebuildWidgets(Screen screen) { screen.init(Minecraft.getInstance(), screen.width, screen.height); }
}
