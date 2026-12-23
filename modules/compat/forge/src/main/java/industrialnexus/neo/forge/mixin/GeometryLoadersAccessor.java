package industrialnexus.neo.forge.mixin;

import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.client.model.geometry.IGeometryLoader;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Forge only takes loaders for the mod that listens, which is this layer for all bundled mods. */
@Mixin(value = ModelEvent.RegisterGeometryLoaders.class, remap = false)
public interface GeometryLoadersAccessor {
    @Accessor(value = "loaders", remap = false)
    Map<ResourceLocation, IGeometryLoader<?>> nexus$loaders();
}
