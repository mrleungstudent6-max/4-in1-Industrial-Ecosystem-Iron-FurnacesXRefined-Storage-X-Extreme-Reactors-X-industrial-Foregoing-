package industrialnexus.back;

import net.minecraft.core.HolderLookup;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.common.extensions.IForgeBlockEntity;

/** What methods of Forge get when they had other parameters. */
public final class AdaptLoader {
    private AdaptLoader() {}

    public static HolderLookup.Provider provider(IForgeBlockEntity entity) { return Adapt.provider((BlockEntity) entity); }

    public static LevelReader reader(BlockGetter level) { return (LevelReader) level; }

    public static BlockGetter reader(LevelReader level) { return level; }
}
