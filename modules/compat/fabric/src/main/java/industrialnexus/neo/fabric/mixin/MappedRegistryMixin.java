package industrialnexus.neo.fabric.mixin;

import industrialnexus.neo.fabric.TagEmpty;
import java.util.stream.Collectors;
import net.minecraft.core.MappedRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagLoader;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MappedRegistry.class)
public abstract class MappedRegistryMixin<T> {
    @Inject(method = "prepareTagReload", at = @At("HEAD"))
    private void nexus$tags(TagLoader.LoadResult<T> tags, CallbackInfoReturnable<Registry.PendingTags<T>> info) {
        if (((MappedRegistry<?>) (Object) this).key().equals(Registries.ITEM)) TagEmpty.filled = tags.tags().entrySet().stream().filter(e -> !e.getValue().isEmpty()).map(e -> e.getKey().location()).collect(Collectors.toUnmodifiableSet());
    }
}
