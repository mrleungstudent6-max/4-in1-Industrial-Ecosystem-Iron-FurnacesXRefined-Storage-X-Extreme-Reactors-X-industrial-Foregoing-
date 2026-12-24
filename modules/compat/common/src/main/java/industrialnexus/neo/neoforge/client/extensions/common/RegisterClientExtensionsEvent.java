package industrialnexus.neo.neoforge.client.extensions.common;

import industrialnexus.neo.bus.api.Event;
import industrialnexus.neo.fml.event.IModBusEvent;
import net.minecraft.world.level.material.Fluid;

import java.util.HashMap;
import java.util.Map;

public final class RegisterClientExtensionsEvent extends Event implements IModBusEvent {
    public static final Map<Fluid, IClientFluidExtensions> FLUIDS = new HashMap<>();

    public void registerFluid(IClientFluidExtensions extensions, Fluid... fluids) {
        for (Fluid fluid : fluids) FLUIDS.put(fluid, extensions);
    }

    @SafeVarargs
    public final void registerFluid(IClientFluidExtensions extensions, net.minecraft.core.Holder<Fluid>... fluids) {
        for (var fluid : fluids) FLUIDS.put(fluid.value(), extensions);
    }

    @SafeVarargs
    public final void registerFluidType(IClientFluidTypeExtensions extensions, net.minecraft.core.Holder<industrialnexus.neo.neoforge.fluids.FluidType>... types) {
        for (var type : types) industrialnexus.neo.ext.client.ClientHooks.FLUID_TYPES.put(type.value(), extensions);
    }
}
