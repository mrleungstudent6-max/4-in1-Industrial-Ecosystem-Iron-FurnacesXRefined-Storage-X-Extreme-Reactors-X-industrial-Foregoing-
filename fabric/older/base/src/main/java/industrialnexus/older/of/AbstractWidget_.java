package industrialnexus.older.of;

import industrialnexus.older.GuiGraphics;
import industrialnexus.older.Hinted;
import industrialnexus.older.Tooltip;
import net.minecraft.Util;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

public final class AbstractWidget_ {
    private AbstractWidget_() {}

    public static int getX(AbstractWidget w) { return w.x; }

    public static int getY(AbstractWidget w) { return w.y; }

    public static void setX(AbstractWidget w, int x) { w.x = x; }

    public static void setY(AbstractWidget w, int y) { w.y = y; }

    public static void setPosition(AbstractWidget w, int x, int y) {
        w.x = x;
        w.y = y;
    }

    public static boolean isHovered(AbstractWidget w) { return w.isHovered; }

    public static void setTooltip(AbstractWidget w, @Nullable Tooltip tooltip) { ((Hinted) w).nexus$tooltip(tooltip); }

    /** Text that is too long moves to and fro. */
    public static void renderScrollingString(GuiGraphics graphics, Font font, Component text, int left, int top, int right, int bottom, int color) {
        int width = font.width(text), room = right - left, y = (top + bottom - 9) / 2 + 1;
        if (width <= room) {
            graphics.drawCenteredString(font, text, (left + right) / 2, y, color);
            return;
        }
        int more = width - room;
        double time = Util.getMillis() / 1000.0, turn = Math.max(more * 0.5, 3);
        double at = Math.sin(Math.PI / 2 * Math.cos(Math.PI * 2 * time / turn)) / 2 + 0.5;
        graphics.enableScissor(left, top, right, bottom);
        graphics.drawString(font, text, left - (int) (at * more), y, color);
        graphics.disableScissor();
    }
}
