// Written for Industrial Nexus (2026-12).
package industrialnexus.neo.forge;

import java.util.List;
import java.util.Set;
import com.llamalad7.mixinextras.MixinExtrasBootstrap;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

/** Starts the MixinExtras that this layer brings, because this version of Forge has none. */
public final class MixinStart implements IMixinConfigPlugin {
    @Override
    public void onLoad(String mixinPackage) { MixinExtrasBootstrap.init(); }

    @Override
    public String getRefMapperConfig() { return null; }

    @Override
    public boolean shouldApplyMixin(String target, String mixin) { return true; }

    @Override
    public void acceptTargets(Set<String> mine, Set<String> others) {}

    @Override
    public List<String> getMixins() { return null; }

    @Override
    public void preApply(String target, ClassNode node, String mixin, IMixinInfo info) {}

    @Override
    public void postApply(String target, ClassNode node, String mixin, IMixinInfo info) {}
}
