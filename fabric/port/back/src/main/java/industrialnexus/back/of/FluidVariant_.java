package industrialnexus.back.of;

import industrialnexus.back.DataComponentPatch;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.minecraft.world.level.material.Fluid;

public final class FluidVariant_ {
    private FluidVariant_() {}

    public static DataComponentPatch getComponents(FluidVariant variant) { return DataComponentPatch.of(variant.copyNbt()); }

    public static FluidVariant of(Fluid fluid, DataComponentPatch patch) { return FluidVariant.of(fluid, patch.isEmpty() ? null : patch.copyTag()); }
}
