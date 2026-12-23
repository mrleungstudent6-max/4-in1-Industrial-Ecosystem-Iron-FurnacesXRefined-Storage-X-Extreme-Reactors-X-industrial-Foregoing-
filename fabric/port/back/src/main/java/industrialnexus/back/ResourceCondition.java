package industrialnexus.back;

import net.minecraft.core.HolderLookup;
import org.jetbrains.annotations.Nullable;

public interface ResourceCondition {
    ResourceConditionType<?> getType();

    boolean test(@Nullable HolderLookup.Provider registries);
}
