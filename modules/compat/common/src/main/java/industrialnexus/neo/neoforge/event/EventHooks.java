package industrialnexus.neo.neoforge.event;

import net.minecraft.core.NonNullList;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ServerLevelAccessor;
import org.jetbrains.annotations.Nullable;

/** Other loaders have no such events for other mods; what vanilla does stays. */
public final class EventHooks {
    private EventHooks() {}

    public static void firePlayerSmeltedEvent(Player player, ItemStack smelted) {}

    public static boolean onPotionAttemptBrew(NonNullList<ItemStack> stacks) { return false; }

    public static void onPotionBrewed(NonNullList<ItemStack> stacks) {}

    public static int getItemBurnTime(ItemStack stack, int burnTime, @Nullable net.minecraft.world.item.crafting.RecipeType<?> type) { return burnTime; }

    public static @Nullable SpawnGroupData finalizeMobSpawn(Mob mob, ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType reason, @Nullable SpawnGroupData data) {
        return mob.finalizeSpawn(level, difficulty, reason, data);
    }
}
