package industrialnexus.neo.ext;

import industrialnexus.neo.neoforge.common.NeoForgeMod;
import industrialnexus.neo.neoforge.common.SoundActions;
import industrialnexus.neo.neoforge.fluids.FluidType;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.util.Util;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;

/** Fluids of vanilla and of other mods have no type of their own on this loader, so one is made from what is known of them. */
public final class FluidTypes {
    private static final Map<Fluid, FluidType> KNOWN = new ConcurrentHashMap<>();
    private FluidTypes() {}

    public static FluidType of(Fluid fluid) { return KNOWN.computeIfAbsent(fluid instanceof FlowingFluid flowing ? flowing.getSource() : fluid, FluidTypes::make); }

    private static FluidType make(Fluid fluid) {
        if (fluid == Fluids.EMPTY) return new FluidType(FluidType.Properties.create().descriptionId("block.minecraft.air"));
        boolean lava = fluid.builtInRegistryHolder().is(FluidTags.LAVA);
        // Vanilla and most mods name only the block of a fluid.
        var block = fluid.defaultFluidState().createLegacyBlock();
        var properties = FluidType.Properties.create()
                .descriptionId(block.isAir() ? Util.makeDescriptionId("fluid", BuiltInRegistries.FLUID.getKey(fluid)) : block.getBlock().getDescriptionId())
                .sound(SoundActions.BUCKET_FILL, fluid.getPickupSound().orElse(lava ? SoundEvents.BUCKET_FILL_LAVA : SoundEvents.BUCKET_FILL))
                .sound(SoundActions.BUCKET_EMPTY, lava ? SoundEvents.BUCKET_EMPTY_LAVA : SoundEvents.BUCKET_EMPTY)
                .lightLevel(block.getLightEmission());
        if (lava) properties.density(3000).viscosity(6000).temperature(1300);
        return new FluidType(properties);
    }
}
