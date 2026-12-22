/*
 * This file is part of Industrial Foregoing.
 *
 * Copyright 2021, Buuz135
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy of
 * this software and associated documentation files (the "Software"), to deal in the
 * Software without restriction, including without limitation the rights to use, copy,
 * modify, merge, publish, distribute, sublicense, and/or sell copies of the Software,
 * and to permit persons to whom the Software is furnished to do so, subject to the
 * following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all copies
 * or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR IMPLIED,
 * INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY, FITNESS FOR A PARTICULAR
 * PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE AUTHORS OR COPYRIGHT HOLDERS BE LIABLE
 * FOR ANY CLAIM, DAMAGES OR OTHER LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE,
 * ARISING FROM, OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE SOFTWARE.
 */

package com.buuz135.industrial.proxy.client.render;



import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import com.buuz135.industrial.block.generator.tile.MycelialReactorTile;
import com.buuz135.industrial.utils.Reference;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.renderpearl.api.pipeline.CompareOp;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent;

public class MycelialReactorTESR implements BlockEntityRenderer<MycelialReactorTile, MycelialReactorTESR.State> {

    private static final RenderType TYPE = RenderTypes.eyes(Identifier.fromNamespaceAndPath(Reference.MOD_ID, "textures/block/mycelial.png"));

    public MycelialReactorTESR(BlockEntityRendererProvider.Context p_173540_) {

    }


    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(MycelialReactorTile tile, State state, float partialTick, Vec3 cameraPosition,
                                   ModelFeatureRenderer.CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(tile, state, partialTick, cameraPosition, breakProgress);
        state.active = tile.getBar().getProgress() != 0;
        state.time = tile.getLevel().getGameTime() + partialTick;
    }

    @Override
    public void submit(State state, PoseStack stack, SubmitNodeCollector collector, CameraRenderState camera) {
        if (!state.active) return;
        stack.pushPose();
        stack.scale(1.5F, 1.5F, 1.5F);
        stack.translate(0.30, 1.75, 0.3D);
        stack.rotate(camera.orientation);
        stack.rotateDegrees(Axis.ZP, ((state.time / 20F) % 360));
        stack.rotateDegrees(Axis.XP, (-90f));

        float wobble = (float) Math.sin(state.time / 20F) * 0.05F;
        drawGlow(stack, collector, wobble, 0F, 0xFF00FFFF);
        drawGlow(stack, collector, -wobble, 0.01F, 0xFFB578FF);
        stack.popPose();
    }

    private void drawGlow(PoseStack pose, SubmitNodeCollector collector, float wobble, float height, int color) {
        collector.submitCustomGeometry(pose, TYPE, (transform, buffer) -> {
            float min = -0.75F + wobble;
            float max = 0.75F - wobble;
            buffer.addVertex(transform, min, height, min).setColor(color).setUv(0, 0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(0xF000F0).setNormal(transform, 0, 1, 0);
            buffer.addVertex(transform, max, height, min).setColor(color).setUv(1, 0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(0xF000F0).setNormal(transform, 0, 1, 0);
            buffer.addVertex(transform, max, height, max).setColor(color).setUv(1, 1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(0xF000F0).setNormal(transform, 0, 1, 0);
            buffer.addVertex(transform, min, height, max).setColor(color).setUv(0, 1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(0xF000F0).setNormal(transform, 0, 1, 0);
        });
    }

    public static class State extends BlockEntityRenderState {
        private boolean active;
        private float time;
    }

    @Override
    public AABB getRenderBoundingBox(MycelialReactorTile blockEntity) {
        return BlockEntityRenderer.super.getRenderBoundingBox(blockEntity).inflate(4);
    }
}
