package industrialnexus.neo.neoforge.client.extensions.common;

import industrialnexus.neo.bus.api.Event;
import industrialnexus.neo.fml.event.IModBusEvent;


public final class RegisterClientExtensionsEvent extends Event implements IModBusEvent {
    public void registerFluidType(IClientFluidTypeExtensions extensions, industrialnexus.neo.neoforge.fluids.FluidType... types) {
        for (var type : types) industrialnexus.neo.ext.client.ClientHooks.FLUID_TYPES.put(type, extensions);
    }

    @SafeVarargs
    public final void registerFluidType(IClientFluidTypeExtensions extensions, net.minecraft.core.Holder<industrialnexus.neo.neoforge.fluids.FluidType>... types) {
        for (var type : types) industrialnexus.neo.ext.client.ClientHooks.FLUID_TYPES.put(type.value(), extensions);
    }
}
