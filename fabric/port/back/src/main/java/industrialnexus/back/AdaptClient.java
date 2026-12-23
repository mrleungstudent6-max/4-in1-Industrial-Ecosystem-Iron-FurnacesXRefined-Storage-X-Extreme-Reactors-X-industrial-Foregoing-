package industrialnexus.back;

import net.minecraft.client.Minecraft;

/** The same, for classes that only the client has. */
public final class AdaptClient {
    private AdaptClient() {}

    public static int mouseX() { return (int) (Minecraft.getInstance().mouseHandler.xpos() * Minecraft.getInstance().getWindow().getGuiScaledWidth() / Minecraft.getInstance().getWindow().getScreenWidth()); }

    public static int mouseY() { return (int) (Minecraft.getInstance().mouseHandler.ypos() * Minecraft.getInstance().getWindow().getGuiScaledHeight() / Minecraft.getInstance().getWindow().getScreenHeight()); }

    public static float tick() { return Minecraft.getInstance().getFrameTime(); }
}
