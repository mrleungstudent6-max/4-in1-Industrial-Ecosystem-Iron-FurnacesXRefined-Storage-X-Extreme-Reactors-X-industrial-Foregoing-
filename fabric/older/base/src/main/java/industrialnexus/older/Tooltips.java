package industrialnexus.older;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.util.FormattedCharSequence;
import org.jetbrains.annotations.Nullable;

/** Tooltips that are drawn after everything else of the screen. */
public final class Tooltips {
    private static @Nullable List<FormattedCharSequence> next;

    private Tooltips() {}

    public static void later(List<FormattedCharSequence> lines) { next = lines; }

    /** The end of a screen. */
    public static void show(PoseStack pose, int x, int y) {
        List<FormattedCharSequence> lines = next;
        next = null;
        if (lines != null) new GuiGraphics(pose).renderTooltip(Minecraft.getInstance().font, lines, x, y);
    }
}
