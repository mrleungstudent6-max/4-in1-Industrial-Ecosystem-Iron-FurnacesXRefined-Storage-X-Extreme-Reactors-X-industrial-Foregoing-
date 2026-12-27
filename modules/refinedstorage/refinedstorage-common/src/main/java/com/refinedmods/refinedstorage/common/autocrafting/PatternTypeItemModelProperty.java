// Modified for Industrial Nexus (2026-12): ported to Minecraft 1.21.3.
package com.refinedmods.refinedstorage.common.autocrafting;

import com.refinedmods.refinedstorage.common.autocrafting.patterngrid.PatternType;
import com.refinedmods.refinedstorage.common.content.DataComponents;

import com.mojang.serialization.MapCodec;
import net.minecraft.client.multiplayer.ClientLevel;
import industrialnexus.models.item.SelectItemModelProperty;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

import static com.refinedmods.refinedstorage.common.util.IdentifierUtil.createIdentifier;

public class PatternTypeItemModelProperty implements SelectItemModelProperty {
    public static final ResourceLocation NAME = createIdentifier("pattern_type");

    public static final MapCodec<PatternTypeItemModelProperty> MAP_CODEC =
        MapCodec.unit(new PatternTypeItemModelProperty());

    @Override
    @Nullable
    public String get(final ItemStack stack, @Nullable final ClientLevel clientLevel,
                           @Nullable final LivingEntity livingEntity, final int i,
                           final ItemDisplayContext itemDisplayContext) {
        final PatternState state = stack.get(DataComponents.INSTANCE.getPatternState());
        if (state == null) {
            return null;
        }
        return state.type().getSerializedName();
    }

    @Override
    public MapCodec<? extends SelectItemModelProperty> type() {
        return MAP_CODEC;
    }
}
