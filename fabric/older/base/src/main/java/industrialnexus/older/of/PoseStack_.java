package industrialnexus.older.of;

import com.mojang.blaze3d.vertex.PoseStack;

public final class PoseStack_ {
    private PoseStack_() {}

    public static void translate(PoseStack pose, float x, float y, float z) { pose.translate((double) x, (double) y, (double) z); }
}
