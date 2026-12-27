package com.refinedmods.refinedstorage.neoforge.grid.view; // Modified for Industrial Nexus (2026-12): changed for Minecraft 1.21.2/1.21.3.

import com.refinedmods.refinedstorage.common.grid.view.AbstractItemGridResourceType;

import java.util.Optional;

import net.minecraft.client.Minecraft;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;

import static java.util.Objects.requireNonNull;

public class ForgeItemGridResourceType extends AbstractItemGridResourceType {
    public static final ForgeItemGridResourceType INSTANCE = new ForgeItemGridResourceType();

    private ForgeItemGridResourceType() {
    }

    @Override
    public Optional<String> getModName(final String modId) {
        return ModList.get().getModContainerById(modId)
            .map(container -> container.getModInfo().getDisplayName());
    }

    @Override
    public String getModId(final ItemStack itemStack) {
        final HolderLookup.Provider registries = requireNonNull(Minecraft.getInstance().level).registryAccess();
        final String creatorModId = itemStack.getItem().getCreatorModId(itemStack);
        if (creatorModId == null) {
            return "";
        }
        return creatorModId;
    }
}
