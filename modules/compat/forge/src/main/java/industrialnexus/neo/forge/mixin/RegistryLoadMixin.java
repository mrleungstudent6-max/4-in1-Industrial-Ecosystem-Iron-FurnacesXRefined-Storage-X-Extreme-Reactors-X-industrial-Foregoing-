package industrialnexus.neo.forge.mixin;

import com.mojang.serialization.Lifecycle;
import industrialnexus.neo.fml.ModList;
import java.util.Optional;
import net.minecraft.core.RegistrationInfo;
import net.minecraft.resources.ResourceManagerRegistryLoadTask;
import net.minecraft.server.packs.repository.KnownPack;
import net.minecraft.server.packs.resources.Resource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * The game warns about experimental settings when a world is opened in which a mod adds ores, damage types and the like with data files.
 * NeoForge and Fabric do not let it do so for mods; here only the bundled ones are left out. Both places are in the lambda of load() that
 * reads one file. Without it the warning is back, and nothing else happens, so it is not required.
 */
@Mixin(ResourceManagerRegistryLoadTask.class)
public abstract class RegistryLoadMixin {
    @Unique
    private static final ThreadLocal<Boolean> NEXUS$OWN = new ThreadLocal<>();

    @Redirect(method = "name=/^lambda\\$load\\$[0-9]+$/", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/packs/resources/Resource;knownPackInfo()Ljava/util/Optional;"), require = 0)
    private Optional<KnownPack> nexus$pack(Resource resource) {
        String pack = resource.sourcePackId();
        NEXUS$OWN.set(pack.startsWith("mod:") && ModList.get().containers().stream().anyMatch(mod -> pack.equals("mod:" + mod.getModId())));
        return resource.knownPackInfo();
    }

    @ModifyVariable(method = "name=/^lambda\\$load\\$[0-9]+$/", at = @At("STORE"), require = 0)
    private RegistrationInfo nexus$info(RegistrationInfo info) { return Boolean.TRUE.equals(NEXUS$OWN.get()) ? new RegistrationInfo(info.knownPackInfo(), Lifecycle.stable()) : info; }
}
