package industrialnexus.back.of;

import industrialnexus.back.RecipeHolder;
import java.util.Collection;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.phys.AABB;

@SuppressWarnings({"unchecked", "rawtypes"})
public final class Player_ {
    private Player_() {}

    public static boolean canInteractWithBlock(Player player, BlockPos pos, double more) {
        double range = (player.isCreative() ? 5 : 4.5) + more;
        return new AABB(pos).distanceToSqr(player.getEyePosition()) < range * range;
    }

    public static boolean hasInfiniteMaterials(Player player) { return player.getAbilities().instabuild; }

    public static void startAutoSpinAttack(Player player, int ticks, float damage, ItemStack stack) { player.startAutoSpinAttack(ticks); }

    /** Holders came here. */
    public static int awardRecipes(Player player, Collection recipes) { return player.awardRecipes(((Collection<Object>) recipes).stream().map(r -> r instanceof RecipeHolder<?> h ? h.value() : (Recipe<?>) r).toList()); }

    public static net.minecraft.world.entity.EquipmentSlot getEquipmentSlotForItem(Player player, ItemStack stack) { return net.minecraft.world.entity.LivingEntity.getEquipmentSlotForItem(stack); }

    public static net.minecraft.world.entity.EquipmentSlot getEquipmentSlotForItem(ItemStack stack) { return net.minecraft.world.entity.LivingEntity.getEquipmentSlotForItem(stack); }
}
