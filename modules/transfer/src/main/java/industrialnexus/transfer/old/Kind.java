// Written for Industrial Nexus (2026-12).
package industrialnexus.transfer.old;

import industrialnexus.transfer.fluid.FluidResource;
import net.neoforged.neoforge.fluids.FluidStack;

/** Fluids of both sides. */
final class Kind {
    private Kind() {}

    static FluidStack toOld(FluidResource fluid, int amount) { return isPlain(fluid) && amount > 0 ? fluid.toStack(amount) : FluidStack.EMPTY; }

    static FluidResource toNew(FluidStack stack) { return stack.isEmpty() ? FluidResource.EMPTY : FluidResource.of(stack); }

    static boolean isPlain(FluidResource fluid) { return !fluid.isEmpty(); }
}
