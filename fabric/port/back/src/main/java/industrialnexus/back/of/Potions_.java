package industrialnexus.back.of;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.alchemy.Potions;

public final class Potions_ {
    public static final Holder WATER = BuiltInRegistries.POTION.wrapAsHolder(Potions.WATER);

    public static final Holder AWKWARD = BuiltInRegistries.POTION.wrapAsHolder(Potions.AWKWARD);
    public static final Holder STRONG_HEALING = BuiltInRegistries.POTION.wrapAsHolder(Potions.STRONG_HEALING);

    private Potions_() {}
}
