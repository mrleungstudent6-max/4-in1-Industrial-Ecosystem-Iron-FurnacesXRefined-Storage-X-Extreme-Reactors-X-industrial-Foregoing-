package industrialnexus.neo.ext;

import net.minecraft.world.entity.item.ItemEntity;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;

/** While a list is set, what an entity drops goes there and not into the level. */
public interface DropCapture {
    /** @return the list that was set before */
    @Nullable Collection<ItemEntity> nexus$capture(@Nullable Collection<ItemEntity> into);

}
