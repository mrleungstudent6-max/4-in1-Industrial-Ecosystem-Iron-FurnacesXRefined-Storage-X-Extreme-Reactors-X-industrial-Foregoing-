package industrialnexus.neo.neoforge.event;

import net.minecraft.core.NonNullList;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ServerLevelAccessor;
import org.jspecify.annotations.Nullable;

/** Other loaders have no such events for other mods; what vanilla does stays. */
public final class EventHooks {
    private EventHooks() {}

    public static void firePlayerSmeltedEvent(Player player, ItemStack smelted, int amount) {}

    public static boolean onPotionAttemptBrew(NonNullList<ItemStack> stacks) { return false; }

    public static void onPotionBrewed(NonNullList<ItemStack> stacks) {}

    public static @Nullable SpawnGroupData finalizeMobSpawn(Mob mob, ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason reason, @Nullable SpawnGroupData data) {
        return mob.finalizeSpawn(level, difficulty, reason, data);
    }

    /** The place to change it is {@code IItemExt.getBurnTime}. */
    public static int getItemBurnTime(net.minecraft.world.item.ItemStack stack, int time, net.minecraft.world.item.crafting.@org.jspecify.annotations.Nullable RecipeType<?> type, net.minecraft.world.level.block.entity.FuelValues fuels) { return time; }
}
