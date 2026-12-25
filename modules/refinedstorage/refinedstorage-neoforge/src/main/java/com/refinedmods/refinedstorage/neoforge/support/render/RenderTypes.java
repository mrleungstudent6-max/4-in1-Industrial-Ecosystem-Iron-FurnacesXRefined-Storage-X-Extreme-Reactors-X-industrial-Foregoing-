// Modified for Industrial Nexus (2026-12): changed for Minecraft 1.21.11.
package com.refinedmods.refinedstorage.neoforge.support.render;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.CoreShaders;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;

import static com.refinedmods.refinedstorage.common.util.IdentifierUtil.MOD_ID;

public final class RenderTypes {
    public static final RenderType DISK_LEDS = RenderType.create(
        MOD_ID + "_disk_leds",
        DefaultVertexFormat.POSITION_COLOR,
        VertexFormat.Mode.QUADS,
        32565,
        false,
        false,
        RenderType.CompositeState.builder()
            .setShaderState(new RenderStateShard.ShaderStateShard(CoreShaders.POSITION_COLOR))
            .createCompositeState(false)
    );

    private RenderTypes() {
    }
}
