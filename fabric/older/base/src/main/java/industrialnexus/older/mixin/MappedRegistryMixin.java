package industrialnexus.older.mixin;

import industrialnexus.older.FabricRegistry;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.Holder;
import net.minecraft.core.MappedRegistry;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(MappedRegistry.class)
public abstract class MappedRegistryMixin<T> {
    @Shadow
    @Final
    private Map<ResourceLocation, Holder.Reference<T>> byLocation;
    @Unique
    private final Map<ResourceLocation, ResourceLocation> nexus$names = new HashMap<>();

    public void addAlias(ResourceLocation old, ResourceLocation now) { nexus$names.put(old, now); }

    @ModifyVariable(method = "get(Lnet/minecraft/resources/ResourceLocation;)Ljava/lang/Object;", at = @At("HEAD"), argsOnly = true)
    private ResourceLocation nexus$name(ResourceLocation id) { return id != null && !nexus$names.isEmpty() && !byLocation.containsKey(id) ? nexus$names.getOrDefault(id, id) : id; }
}
