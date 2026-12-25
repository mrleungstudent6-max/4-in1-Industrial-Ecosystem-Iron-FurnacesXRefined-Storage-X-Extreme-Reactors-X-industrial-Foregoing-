// Modified for Industrial Nexus (2026-12): changed for Minecraft 1.21.11.
package com.refinedmods.refinedstorage.common.support.render;

import com.refinedmods.refinedstorage.common.support.resource.FluidResource;

import java.util.List;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.GuiGraphics;
import com.refinedmods.refinedstorage.common.past.SubmitNodeCollector;
import net.minecraft.network.chat.Component;

public interface FluidRenderer {
    void render(GuiGraphics graphics, int x, int y, FluidResource resource);

    void render(PoseStack poseStack, SubmitNodeCollector nodes, int light, long seed, FluidResource resource);

    List<Component> getTooltip(FluidResource resource);

    Component getDisplayName(FluidResource resource);
}
