package industrialnexus.back.of;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.ConfirmLinkScreen;
import net.minecraft.client.gui.screens.Screen;

public final class ConfirmLinkScreen_ {
    private ConfirmLinkScreen_() {}

    public static Button.OnPress confirmLink(Screen screen, String link) { return ConfirmLinkScreen.confirmLink(link, screen, false); }
}
