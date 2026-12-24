package industrialnexus.core.fabric;

import java.util.List;
import java.util.Set;

import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

/** Leaves out the mixins of a module that is switched off. */
public final class ModuleMixins implements IMixinConfigPlugin {
    private boolean apply = true;

    @Override
    public void onLoad(String mixinPackage) {
        if (mixinPackage.startsWith("com.refinedmods.")) apply = !Modules.isOff("refinedstorage");
        else if (mixinPackage.startsWith("com.buuz135.")) apply = !Modules.isOff("industrialforegoing");
        // Our own mixin is only there for switched off modules.
        else apply = Modules.SWITCHES.keySet().stream().anyMatch(Modules::isOff);
    }

    @Override
    public String getRefMapperConfig() { return null; }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) { return apply; }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {}

    @Override
    public List<String> getMixins() { return null; }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {}

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {}
}
