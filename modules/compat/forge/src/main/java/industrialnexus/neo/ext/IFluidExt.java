package industrialnexus.neo.ext;

import industrialnexus.neo.neoforge.fluids.FluidType;
import net.minecraft.world.level.material.Fluid;

/** Methods that NeoForge adds to fluids. */
public interface IFluidExt {
    default FluidType nexusFluidType() { return FluidTypes.of((Fluid) this); }
}
