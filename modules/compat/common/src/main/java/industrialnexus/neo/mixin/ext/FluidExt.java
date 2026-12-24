package industrialnexus.neo.mixin.ext;

import org.spongepowered.asm.mixin.Mixin;

@Mixin(net.minecraft.world.level.material.Fluid.class)
public abstract class FluidExt implements industrialnexus.neo.ext.IFluidExt {}
