package industrialnexus.neo.ext;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;

/** The added methods of blocks and items that vanilla has to ask. */
public final class BlockHooks {
    public static final Overrides LIGHT = new Overrides(IBlockExt.class, "getLightEmission", BlockState.class, BlockGetter.class, BlockPos.class);
    public static final Overrides SOIL = new Overrides(IBlockExt.class, "canSustainPlant", BlockState.class, BlockGetter.class, BlockPos.class, Direction.class, BlockState.class);
    public static final Overrides REMOVAL = new Overrides(IBlockExt.class, "onDestroyedByPlayer", BlockState.class, Level.class, BlockPos.class, Player.class, ItemStack.class, boolean.class, FluidState.class);
    public static final Overrides PICK = new Overrides(IBlockExt.class, "getCloneItemStack", BlockState.class, net.minecraft.world.phys.HitResult.class, net.minecraft.world.level.LevelReader.class, BlockPos.class, Player.class);
    public static final Overrides ATTRIBUTES = new Overrides(IItemExt.class, "getDefaultAttributeModifiers", ItemStack.class);

    private BlockHooks() {}
}
