package industrialnexus.back;

import net.minecraft.core.HolderLookup;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

public final class Item$TooltipContext {
    public static final Item$TooltipContext EMPTY = new Item$TooltipContext(null);
    private final @Nullable Level level;

    private Item$TooltipContext(@Nullable Level level) { this.level = level; }

    public static Item$TooltipContext of(@Nullable Level level) { return level == null ? EMPTY : new Item$TooltipContext(level); }

    public @Nullable Level level() { return level; }

    public HolderLookup.Provider registries() { return level == null ? Back.registries() : level.registryAccess(); }

    public float tickRate() { return 20; }
}
