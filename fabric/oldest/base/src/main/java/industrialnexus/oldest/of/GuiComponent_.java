package industrialnexus.oldest.of;

import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;

public final class GuiComponent_ {
    private GuiComponent_() {}

    public static void enableScissor(int left, int top, int right, int bottom) {
        Window window = Minecraft.getInstance().getWindow();
        double scale = window.getGuiScale();
        RenderSystem.enableScissor((int) (left * scale), (int) (window.getHeight() - bottom * scale), Math.max(0, (int) ((right - left) * scale)), Math.max(0, (int) ((bottom - top) * scale)));
    }

    public static void disableScissor() { RenderSystem.disableScissor(); }
}
