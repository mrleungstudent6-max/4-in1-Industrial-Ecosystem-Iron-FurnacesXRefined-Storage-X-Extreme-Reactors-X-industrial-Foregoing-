package industrialnexus.older;

import net.minecraft.core.RegistryAccess;
import net.minecraft.world.entity.player.ProfilePublicKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootContext;
import org.jetbrains.annotations.Nullable;

/** Parameters that the methods in rules-1.19.2.txt have only in one of the versions. */
public final class Adapt {
    private Adapt() {}

    public static RegistryAccess registries() { return Older.registries(); }

    public static @Nullable ProfilePublicKey noKey() { return null; }

    public static @Nullable Level noLevel() { return null; }

    public static BlockState state(Block block) { return block.defaultBlockState(); }

    public static LootContext.Builder loot(LootParams$Builder builder) { return builder.context; }

    public static LootParams$Builder loot(LootContext.Builder builder) { return new LootParams$Builder(builder); }
}
