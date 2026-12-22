package industrialnexus.neo.ext;

import industrialnexus.neo.neoforge.common.SoundAction;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.material.Fluid;
import org.jspecify.annotations.Nullable;

/** Properties that NeoForge adds to fluids. */
public interface IFluidPropertiesExt {
    default ExtraFluidProperties nexus$extra() { throw new AssertionError(); }

    private Fluid.Properties self() { return (Fluid.Properties) this; }

    default Fluid.Properties descriptionId(String id) {
        nexus$extra().descriptionId = id;
        return self();
    }

    default Fluid.Properties lightEmission(int light) {
        nexus$extra().light = light;
        return self();
    }

    default Fluid.Properties sound(SoundAction action, @Nullable SoundEvent sound) {
        nexus$extra().sounds.put(action, sound);
        return self();
    }
}
