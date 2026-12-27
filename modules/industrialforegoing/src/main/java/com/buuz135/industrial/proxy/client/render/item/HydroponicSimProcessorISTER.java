// Modified for Industrial Nexus (2026-12): changed for Minecraft 1.21.11.
package com.buuz135.industrial.proxy.client.render.item;

import com.buuz135.industrial.item.HydroponicSimulationProcessorItem;
import com.buuz135.industrial.utils.IFAttachments;
import com.mojang.serialization.MapCodec;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import industrialnexus.models.item.ItemModel;
import industrialnexus.models.item.ItemModelResolver;
import industrialnexus.models.item.ItemModels;
import industrialnexus.models.item.ItemStackRenderState;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;


public record HydroponicSimProcessorISTER(ItemModel base) implements ItemModel {

    @Override
    public void update(ItemStackRenderState output, ItemStack stack, ItemModelResolver resolver, ItemDisplayContext context,
                       ClientLevel level, LivingEntity owner, int seed) {
        var tag = stack.get(IFAttachments.HYDROPONIC_SIMULATION_PROCESSOR);
        ItemStack crop = tag == null ? ItemStack.EMPTY : new HydroponicSimulationProcessorItem.Simulation(tag).getCrop();
        boolean showCrop = context == ItemDisplayContext.GUI && net.minecraft.client.gui.screens.Screen.hasShiftDown();
        if (crop.isEmpty() || !showCrop) base.update(output, stack, resolver, context, level, owner, seed);
        if (!crop.isEmpty() && crop.getItem() != stack.getItem()) {
            if (showCrop) {
                resolver.appendItemLayers(output, crop, context, level, owner, seed);
            } else {
                var preview = new ItemStackRenderState();
                resolver.updateForTopItem(preview, crop, context, false, level, owner, seed);
                output.newLayer().setupSpecialModel(new CropPreview(), preview, industrialnexus.models.FixedModel.EMPTY);
            }
        }
    }

    private static class CropPreview implements industrialnexus.models.item.SpecialModelRenderer<ItemStackRenderState> {
        @Override
        public void render(ItemStackRenderState state, ItemDisplayContext context, com.mojang.blaze3d.vertex.PoseStack pose,
                           net.minecraft.client.renderer.MultiBufferSource buffers, int light, int overlay, boolean foil) {
            if (state == null) return;
            pose.pushPose();
            pose.translate(0.65, 0.3, 0.8);
            pose.scale(0.5F, 0.5F, 0.5F);
            state.render(pose, buffers, light, overlay);
            pose.popPose();
        }
    }

    public record Unbaked(ItemModel.Unbaked base) implements ItemModel.Unbaked {
        public static final MapCodec<Unbaked> CODEC = ItemModels.CODEC.fieldOf("base").xmap(Unbaked::new, Unbaked::base);

        @Override
        public MapCodec<Unbaked> type() {
            return CODEC;
        }

        @Override
        public ItemModel bake(industrialnexus.models.ModelBaker baker) {
            return new HydroponicSimProcessorISTER(base.bake(baker));
        }

        @Override
        public void resolveDependencies(UnbakedModel.Resolver resolver) {
            base.resolveDependencies(resolver);
        }
    }
}
