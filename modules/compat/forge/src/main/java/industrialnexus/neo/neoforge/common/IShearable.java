package industrialnexus.neo.neoforge.common;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Shearable;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.IForgeShearable;
import org.jetbrains.annotations.Nullable;

/** Passes on to what Forge has for the same. */
public interface IShearable {
    default boolean isShearable(@Nullable Player player, ItemStack item, Level level, BlockPos pos) {
        return this instanceof IForgeShearable forge ? forge.isShearable(item, level, pos) : !(this instanceof Shearable shearable) || shearable.readyForShearing();
    }

    default List<ItemStack> onSheared(@Nullable Player player, ItemStack item, Level level, BlockPos pos) { return this instanceof IForgeShearable forge ? forge.onSheared(player, item, level, pos, 0) : List.of(); }
}
