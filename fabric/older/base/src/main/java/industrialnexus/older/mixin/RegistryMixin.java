package industrialnexus.older.mixin;

import industrialnexus.older.FabricRegistry;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(Registry.class)
public abstract class RegistryMixin implements FabricRegistry {
    @Override
    public void addAlias(ResourceLocation old, ResourceLocation now) { throw new UnsupportedOperationException(); }
}
