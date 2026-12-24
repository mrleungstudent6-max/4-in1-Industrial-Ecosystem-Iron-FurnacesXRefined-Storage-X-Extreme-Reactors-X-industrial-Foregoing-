package industrialnexus.older;

import net.minecraft.core.RegistryAccess;
import net.minecraft.world.item.CreativeModeTab;

public record CreativeModeTab$ItemDisplayParameters(FeatureFlagSet enabledFeatures, boolean hasPermissions, RegistryAccess holders) {}
