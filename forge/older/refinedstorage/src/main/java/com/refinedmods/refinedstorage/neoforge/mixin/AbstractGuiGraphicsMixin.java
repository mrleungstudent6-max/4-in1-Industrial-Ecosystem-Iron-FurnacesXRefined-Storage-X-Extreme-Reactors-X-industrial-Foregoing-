package com.refinedmods.refinedstorage.neoforge.mixin;

import com.refinedmods.refinedstorage.common.autocrafting.PatternRendering;

import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The renderer of items draws them on screens in 1.19.2. Changed for Industrial Nexus in 2026-12. */
@Mixin(ItemRenderer.class)
public abstract class AbstractGuiGraphicsMixin {
    @Shadow
    private void tryRenderGuiItem(@Nullable final LivingEntity entity, final ItemStack stack, final int x, final int y, final int seed, final int z) {
        throw new AssertionError();
    }

    @Inject(method = "tryRenderGuiItem(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;IIII)V", at = @At("HEAD"), cancellable = true)
    private void renderItem(@Nullable final LivingEntity entity, final ItemStack stack, final int x, final int y, final int seed, final int z, final CallbackInfo ci) {
        if (PatternRendering.canDisplayOutput(stack)) {
            PatternRendering.getOutput(stack).ifPresent(output -> {
                tryRenderGuiItem(entity, output, x, y, seed, z);
                ci.cancel();
            });
        }
    }
}
