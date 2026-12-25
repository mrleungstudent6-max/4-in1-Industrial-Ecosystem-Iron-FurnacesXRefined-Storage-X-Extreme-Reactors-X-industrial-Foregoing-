// Modified for Industrial Nexus (2026-12): changed for Minecraft 1.21.11.
package com.refinedmods.refinedstorage.common.support.energy;

import com.refinedmods.refinedstorage.common.content.LootFunctions;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;
import com.mojang.serialization.MapCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;

import static com.refinedmods.refinedstorage.common.util.IdentifierUtil.createIdentifier;

public class EnergyLootItemFunction extends AbstractEnergyLootItemFunction {
    public static final MapCodec<EnergyLootItemFunction> FUNCTION_CODEC =
        MapCodec.unit(EnergyLootItemFunction::new);
    public static final ResourceLocation NAME = createIdentifier("energy");

    @Override
    public LootItemFunctionType<? extends LootItemFunction> getType() {
        return LootFunctions.INSTANCE.getEnergy();
    }
}
