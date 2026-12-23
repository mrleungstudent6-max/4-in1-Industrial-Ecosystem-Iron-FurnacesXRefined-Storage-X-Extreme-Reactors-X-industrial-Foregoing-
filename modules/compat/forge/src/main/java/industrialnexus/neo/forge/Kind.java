package industrialnexus.neo.forge;

import net.minecraftforge.fluids.FluidStack;

/** Fluids of both sides. Forge's fluids may have NBT and ours components, and neither can say what the other means, so such fluids do not cross. */
final class Kind {
    private Kind() {}

    static FluidStack toForge(industrialnexus.neo.neoforge.fluids.FluidStack fluid) { return fluid.isEmpty() || !fluid.isComponentsPatchEmpty() ? FluidStack.EMPTY : new FluidStack(fluid.getFluid(), fluid.getAmount()); }

    static industrialnexus.neo.neoforge.fluids.FluidStack toNeo(FluidStack fluid) {
        return fluid.isEmpty() || fluid.hasTag() ? industrialnexus.neo.neoforge.fluids.FluidStack.EMPTY : new industrialnexus.neo.neoforge.fluids.FluidStack(fluid.getFluid(), fluid.getAmount());
    }

    static net.minecraftforge.fluids.capability.IFluidHandler.FluidAction toForge(industrialnexus.neo.neoforge.fluids.capability.IFluidHandler.FluidAction action) {
        return action.execute() ? net.minecraftforge.fluids.capability.IFluidHandler.FluidAction.EXECUTE : net.minecraftforge.fluids.capability.IFluidHandler.FluidAction.SIMULATE;
    }

    static industrialnexus.neo.neoforge.fluids.capability.IFluidHandler.FluidAction toNeo(net.minecraftforge.fluids.capability.IFluidHandler.FluidAction action) {
        return action.execute() ? industrialnexus.neo.neoforge.fluids.capability.IFluidHandler.FluidAction.EXECUTE : industrialnexus.neo.neoforge.fluids.capability.IFluidHandler.FluidAction.SIMULATE;
    }
}
