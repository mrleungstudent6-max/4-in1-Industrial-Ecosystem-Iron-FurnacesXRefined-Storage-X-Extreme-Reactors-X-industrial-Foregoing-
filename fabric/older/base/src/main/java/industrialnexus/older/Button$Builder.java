package industrialnexus.older;

import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

public final class Button$Builder {
    private final Component text;
    private final Button.OnPress press;
    private @Nullable Tooltip tooltip;
    private int x, y, width = 150, height = 20;

    public Button$Builder(Component text, Button.OnPress press) {
        this.text = text;
        this.press = press;
    }

    public Button$Builder pos(int x, int y) {
        this.x = x;
        this.y = y;
        return this;
    }

    public Button$Builder width(int width) {
        this.width = width;
        return this;
    }

    public Button$Builder size(int width, int height) {
        this.width = width;
        this.height = height;
        return this;
    }

    public Button$Builder bounds(int x, int y, int width, int height) { return pos(x, y).size(width, height); }

    public Button$Builder tooltip(@Nullable Tooltip tooltip) {
        this.tooltip = tooltip;
        return this;
    }

    public Button build() {
        Button button = new Button(x, y, width, height, text, press);
        ((Hinted) button).nexus$tooltip(tooltip);
        return button;
    }
}
