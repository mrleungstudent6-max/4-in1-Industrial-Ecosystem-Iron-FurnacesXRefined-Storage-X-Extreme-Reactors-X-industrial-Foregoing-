// Modified for Industrial Nexus (2026-12): changed for Minecraft 1.21.11.
package com.refinedmods.refinedstorage.common.api.support.resource;

import com.refinedmods.refinedstorage.api.resource.ResourceKey;

import java.util.List;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.GuiGraphics;
import com.refinedmods.refinedstorage.common.past.SubmitNodeCollector;
import net.minecraft.network.chat.Component;
import org.apiguardian.api.API;

@API(status = API.Status.STABLE, since = "2.0.0-milestone.2.13")
public interface ResourceRendering {
    default String formatAmount(final long amount) {
        return formatAmount(amount, false);
    }

    String formatAmount(long amount, boolean withUnits);

    Component getDisplayName(ResourceKey resource);

    List<Component> getTooltip(ResourceKey resource);

    void render(ResourceKey resource, GuiGraphics graphics, int x, int y);

    void render(ResourceKey resource, PoseStack poseStack, SubmitNodeCollector nodes, int light, long seed);
}
