package industrialnexus.neo.forge;

import industrialnexus.neo.neoforge.transfer.fluid.FluidResource;
import net.minecraftforge.fluids.FluidStack;

/** Fluids of both sides. Forge's fluids may have NBT and ours components, and neither can say what the other means, so such fluids do not cross. */
final class Kind {
    private Kind() {}

    static FluidStack toForge(FluidResource fluid, int amount) { return isPlain(fluid) && amount > 0 ? new FluidStack(fluid.getFluid(), amount) : FluidStack.EMPTY; }

    static FluidResource toNeo(FluidStack stack) { return stack.isEmpty() || stack.hasTag() ? FluidResource.EMPTY : FluidResource.of(stack.getFluid()); }

    static boolean isPlain(FluidResource fluid) { return !fluid.isEmpty() && fluid.getComponentsPatch().isEmpty(); }
}
