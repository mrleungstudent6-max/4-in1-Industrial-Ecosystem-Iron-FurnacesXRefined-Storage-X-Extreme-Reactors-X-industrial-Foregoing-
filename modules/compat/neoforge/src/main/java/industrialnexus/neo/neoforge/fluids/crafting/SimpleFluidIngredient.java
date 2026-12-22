/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

// Copied from NeoForge 26.4.1.5-beta for Industrial Nexus (2026-12); the package was renamed so that it cannot clash with NeoForge.
package industrialnexus.neo.neoforge.fluids.crafting;

import com.mojang.serialization.Codec;
import java.util.stream.Stream;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.registries.codec.HolderSetCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import industrialnexus.neo.neoforge.common.NeoForgeMod;
import industrialnexus.neo.neoforge.fluids.FluidInstance;
import industrialnexus.neo.neoforge.fluids.FluidStack;
import industrialnexus.neo.neoforge.fluids.crafting.display.FluidTagSlotDisplay;
import org.jspecify.annotations.Nullable;

/**
 * Fluid ingredient that matches the fluids specified by the given {@link HolderSet}.
 * Most commonly, this will either be a list of fluids or a fluid tag.
 * <p>
 * Unlike with ingredients, this is technically an explicit "type" of fluid ingredient,
 * though in JSON, it is still written <b>without</b> a type field, see {@link FluidIngredientCodecs#codec()}
 */
public class SimpleFluidIngredient extends FluidIngredient {
    private static final Codec<HolderSet<Fluid>> HOLDER_SET_NO_EMPTY_FLUID = HolderSetCodec.create(
            Registries.FLUID, FluidInstance.FLUID_HOLDER_CODEC, false);

    public static final Codec<SimpleFluidIngredient> CODEC = ExtraCodecs.nonEmptyHolderSet(HOLDER_SET_NO_EMPTY_FLUID)
            .xmap(SimpleFluidIngredient::new, SimpleFluidIngredient::fluidSet);

    public static final StreamCodec<RegistryFriendlyByteBuf, SimpleFluidIngredient> CONTENTS_STREAM_CODEC = ByteBufCodecs.holderSet(Registries.FLUID)
            .map(SimpleFluidIngredient::new, SimpleFluidIngredient::fluidSet);

    private final HolderSet<Fluid> values;

    public SimpleFluidIngredient(HolderSet<Fluid> values) {
        if (values.unwrapKey().isEmpty()) {
            values.unwrap().ifRight(list -> {
                if (list.isEmpty()) {
                    throw new UnsupportedOperationException("Fluid ingredients can't be empty!");
                } else if (list.contains(Fluids.EMPTY.builtInRegistryHolder())) {
                    throw new UnsupportedOperationException("Fluid ingredients can't contain the empty fluid");
                }
            });
        }
        this.values = values;
    }

    @Override
    public boolean test(FluidStack fluidStack) {
        return values.contains(fluidStack.typeHolder());
    }

    @Override
    protected Stream<Holder<Fluid>> generateFluids() {
        return values.stream();
    }

    @Override
    public boolean isSimple() {
        return true;
    }

    @Override
    public FluidIngredientType<?> getType() {
        return NeoForgeMod.SIMPLE_FLUID_INGREDIENT_TYPE.get();
    }

    @Override
    public SlotDisplay display() {
        return values.unwrapKey()
                .<SlotDisplay>map(FluidTagSlotDisplay::new)
                .orElseGet(super::display);
    }

    @Override
    public int hashCode() {
        return this.fluidSet().hashCode();
    }

    @Override
    public boolean equals(@Nullable Object obj) {
        if (this == obj) return true;
        return obj instanceof SimpleFluidIngredient other && other.fluidSet().equals(this.fluidSet());
    }

    public HolderSet<Fluid> fluidSet() {
        return values;
    }
}
