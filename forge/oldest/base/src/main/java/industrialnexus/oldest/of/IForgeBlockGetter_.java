package industrialnexus.oldest.of;

import industrialnexus.oldest.ModelDataManager;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.extensions.IForgeBlockGetter;
import org.jetbrains.annotations.Nullable;

public final class IForgeBlockGetter_ {
    private IForgeBlockGetter_() {}

    public static @Nullable ModelDataManager getModelDataManager(IForgeBlockGetter level) { return level instanceof Level world ? new ModelDataManager(world) : null; }
}
