package industrialnexus.back.of;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.PotionBrewing;

public final class PotionBrewing_ {
    private PotionBrewing_() {}

    public static ItemStack mix(PotionBrewing brewing, ItemStack ingredient, ItemStack potion) { return PotionBrewing.mix(ingredient, potion); }

    public static boolean hasMix(PotionBrewing brewing, ItemStack potion, ItemStack ingredient) { return PotionBrewing.hasMix(potion, ingredient); }

    public static boolean isIngredient(PotionBrewing brewing, ItemStack stack) { return PotionBrewing.isIngredient(stack); }
}
