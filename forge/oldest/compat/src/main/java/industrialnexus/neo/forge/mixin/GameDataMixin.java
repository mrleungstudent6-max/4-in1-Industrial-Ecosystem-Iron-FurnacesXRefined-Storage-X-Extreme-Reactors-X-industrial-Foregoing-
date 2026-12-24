package industrialnexus.neo.forge.mixin;

import industrialnexus.neo.fml.ModList;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.registries.GameData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Forge reports every name that does not begin with the id of the mod that registers it. This layer registers for all bundled mods. */
@Mixin(value = GameData.class, remap = false)
public abstract class GameDataMixin {
    @Inject(method = "checkPrefix", at = @At("HEAD"), cancellable = true, remap = false)
    private static void nexus$ours(String name, boolean report, CallbackInfoReturnable<ResourceLocation> info) {
        int end = name.indexOf(':');
        String mod = end < 0 ? "" : name.substring(0, end);
        if (mod.equals("industrialnexus") || ModList.get().getModFileById(mod) != null) info.setReturnValue(new ResourceLocation(name));
    }
}
