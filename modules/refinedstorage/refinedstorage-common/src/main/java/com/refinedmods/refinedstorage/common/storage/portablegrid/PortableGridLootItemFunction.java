// Modified for Industrial Nexus (2026-12): changed for Minecraft 1.21.11.
package com.refinedmods.refinedstorage.common.storage.portablegrid;

import com.refinedmods.refinedstorage.common.content.LootFunctions;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;
import com.refinedmods.refinedstorage.common.support.energy.AbstractEnergyLootItemFunction;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

public class PortableGridLootItemFunction extends AbstractEnergyLootItemFunction {
    public static final MapCodec<PortableGridLootItemFunction> FUNCTION_CODEC =
        MapCodec.unit(PortableGridLootItemFunction::new);

    @Override
    public ItemStack apply(final ItemStack itemStack, final LootContext lootContext) {
        final BlockEntity blockEntity = lootContext.getParameter(LootContextParams.BLOCK_ENTITY);
        if (blockEntity instanceof AbstractPortableGridBlockEntity portableGrid) {
            PortableGridBlockItem.setDiskInventory(
                itemStack,
                portableGrid.getDiskInventory(),
                lootContext.getLevel().registryAccess()
            );
        }
        return super.apply(itemStack, lootContext);
    }

    @Override
    public LootItemFunctionType<? extends LootItemFunction> getType() {
        return LootFunctions.INSTANCE.getPortableGrid();
    }
}
