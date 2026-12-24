package industrialnexus.older.of;

import com.mojang.math.Matrix4f;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.FormattedCharSequence;

public final class Font_ {
    private Font_() {}

    public static int drawInBatch(Font font, String text, float x, float y, int color, boolean shadow, Matrix4f pose, MultiBufferSource buffers, Font.DisplayMode mode, int back, int light) {
        return font.drawInBatch(text, x, y, color, shadow, pose, buffers, mode == Font.DisplayMode.SEE_THROUGH, back, light);
    }

    public static int drawInBatch(Font font, FormattedCharSequence text, float x, float y, int color, boolean shadow, Matrix4f pose, MultiBufferSource buffers, Font.DisplayMode mode, int back, int light) {
        return font.drawInBatch(text, x, y, color, shadow, pose, buffers, mode == Font.DisplayMode.SEE_THROUGH, back, light);
    }
}
