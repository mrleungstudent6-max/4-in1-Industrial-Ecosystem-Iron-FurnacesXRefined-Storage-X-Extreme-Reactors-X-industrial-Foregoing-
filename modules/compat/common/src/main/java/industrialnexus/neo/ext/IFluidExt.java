package industrialnexus.neo.ext;

import industrialnexus.neo.neoforge.common.SoundAction;
import industrialnexus.neo.neoforge.common.SoundActions;
import industrialnexus.neo.neoforge.fluids.FluidStack;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Util;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import org.jspecify.annotations.Nullable;

/** Methods that NeoForge adds to fluids. */
public interface IFluidExt {
    default ExtraFluidProperties nexus$extra() { return ExtraFluidProperties.NONE; }

    private Fluid self() { return (Fluid) this; }

    default String getDescriptionId() {
        Fluid fluid = self();
        if (nexus$extra().descriptionId != null) return nexus$extra().descriptionId;
        if (fluid == Fluids.EMPTY) return "block.minecraft.air";
        // Vanilla and most mods name only the block of a fluid.
        var block = fluid.defaultFluidState().createLegacyBlock().getBlock();
        return block.defaultBlockState().isAir() ? Util.makeDescriptionId("fluid", BuiltInRegistries.FLUID.getKey(fluid)) : block.getDescriptionId();
    }

    default Component getDescription() { return Component.translatable(getDescriptionId()); }

    default Component getDescription(FluidStack stack) { return getDescription(); }

    default String getDescriptionId(FluidStack stack) { return getDescriptionId(); }

    default int getLightEmission() { return self() == Fluids.LAVA ? 15 : nexus$extra().light; }

    default @Nullable SoundEvent getSound(SoundAction action) {
        SoundEvent sound = nexus$extra().sounds.get(action);
        if (sound != null || action != SoundActions.BUCKET_EMPTY) return sound;
        return self() == Fluids.LAVA ? SoundEvents.BUCKET_EMPTY_LAVA : SoundEvents.BUCKET_EMPTY;
    }

    default boolean isVaporizedOnPlacement() { return self().builtInRegistryHolder().is(FluidTags.WATER); }
}
