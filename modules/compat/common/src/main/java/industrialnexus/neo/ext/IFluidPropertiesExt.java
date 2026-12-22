package industrialnexus.neo.ext;

import industrialnexus.neo.neoforge.common.SoundAction;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.pathfinder.PathType;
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

    // Vanilla only drowns, pushes, carries or puts out in water, which is found by its tag, so other fluids do none of it anyway.
    default Fluid.Properties canDrown(boolean value) { return self(); }

    default Fluid.Properties canExtinguish(boolean value) { return self(); }

    default Fluid.Properties supportsBoating(boolean value) { return self(); }

    default Fluid.Properties canHydrate(boolean value) { return self(); }

    default Fluid.Properties canPushEntity(boolean value) { return self(); }

    default Fluid.Properties pathType(@Nullable PathType type) { return type == PathType.WALKABLE ? self().pathfindable() : self(); }
}
