// Modified for Industrial Nexus (2026-12): ported to Minecraft 1.21.10.
package com.refinedmods.refinedstorage.common.support.exportingindicator;

import com.refinedmods.refinedstorage.common.support.Sprites;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.jspecify.annotations.Nullable;

import static com.refinedmods.refinedstorage.common.util.IdentifierUtil.createTranslation;

public enum ExportingIndicator {
    NONE(null),
    DESTINATION_DOES_NOT_ACCEPT_RESOURCE(Sprites.WARNING),
    RESOURCE_MISSING(Sprites.WARNING),
    AUTOCRAFTING_WAS_STARTED(Sprites.AUTOCRAFTING_INDICATOR),
    AUTOCRAFTING_MISSING_RESOURCES(Sprites.WARNING);

    private final Component tooltip;
    @Nullable
    private final ResourceLocation sprite;

    ExportingIndicator(@Nullable final ResourceLocation sprite) {
        this.tooltip = createTranslation("gui", "exporting_indicator." + name().toLowerCase());
        this.sprite = sprite;
    }

    @Nullable
    public ResourceLocation getSprite() {
        return sprite;
    }

    public Component getTooltip() {
        return tooltip;
    }
}
