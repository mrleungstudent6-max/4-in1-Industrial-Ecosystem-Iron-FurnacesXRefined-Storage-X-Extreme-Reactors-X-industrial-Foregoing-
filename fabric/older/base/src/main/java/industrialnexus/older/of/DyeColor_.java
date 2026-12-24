package industrialnexus.older.of;

import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.material.MaterialColor;

public final class DyeColor_ {
    private DyeColor_() {}

    public static MaterialColor getMapColor(DyeColor color) { return color.getMaterialColor(); }
}
