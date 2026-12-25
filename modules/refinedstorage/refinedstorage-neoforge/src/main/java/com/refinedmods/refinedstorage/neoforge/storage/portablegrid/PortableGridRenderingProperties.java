// Modified for Industrial Nexus (2026-12): ported to Minecraft 1.21.10.
package com.refinedmods.refinedstorage.neoforge.storage.portablegrid;

import net.minecraft.resources.ResourceLocation;

import static com.refinedmods.refinedstorage.common.util.IdentifierUtil.createIdentifier;

class PortableGridRenderingProperties {
    static final ResourceLocation ACTIVE_MODEL = createIdentifier("block/portable_grid/active");
    static final ResourceLocation INACTIVE_MODEL = createIdentifier("block/portable_grid/inactive");
    static final ResourceLocation INACTIVE_LED_MODEL = createIdentifier("block/disk/led/inactive");
    static final ResourceLocation NEAR_CAPACITY_LED_MODEL = createIdentifier("block/disk/led/near_capacity");
    static final ResourceLocation NORMAL_LED_MODEL = createIdentifier("block/disk/led/normal");
    static final ResourceLocation FULL_LED_MODEL = createIdentifier("block/disk/led/full");

    private PortableGridRenderingProperties() {
    }
}
