package industrialnexus.older;

import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

/** What a button says when the mouse is over it. */
public final class Tooltip {
    private final Component text;

    private Tooltip(Component text) { this.text = text; }

    public static Tooltip create(Component text) { return new Tooltip(text); }

    public List<FormattedCharSequence> lines() { return Minecraft.getInstance().font.split(text, 170); }
}
