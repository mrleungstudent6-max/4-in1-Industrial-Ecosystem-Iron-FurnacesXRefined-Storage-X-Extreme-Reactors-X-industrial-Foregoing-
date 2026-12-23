package industrialnexus.back.of;

import net.minecraft.world.item.DyeColor;

public final class DyeColor_ {
    private DyeColor_() {}

    public static int getTextureDiffuseColor(DyeColor color) {
        float[] c = color.getTextureDiffuseColors();
        return 0xFF000000 | Math.round(c[0] * 255) << 16 | Math.round(c[1] * 255) << 8 | Math.round(c[2] * 255);
    }
}
