package industrialnexus.older.of;

import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.ConfirmLinkScreen;
import net.minecraft.client.gui.screens.Screen;

public final class ConfirmLinkScreen_ {
    private ConfirmLinkScreen_() {}

    public static Button.OnPress confirmLink(String link, Screen from, boolean trusted) {
        return button -> Minecraft.getInstance().setScreen(new ConfirmLinkScreen(yes -> {
            if (yes) Util.getPlatform().openUri(link);
            Minecraft.getInstance().setScreen(from);
        }, link, trusted));
    }
}
