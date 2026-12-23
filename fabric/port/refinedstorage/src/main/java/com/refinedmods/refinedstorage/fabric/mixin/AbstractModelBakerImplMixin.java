package com.refinedmods.refinedstorage.fabric.mixin;

import com.refinedmods.refinedstorage.common.util.IdentifierUtil;
import com.refinedmods.refinedstorage.fabric.support.render.EmissiveModelRegistry;
import net.minecraft.client.renderer.block.model.BlockModel;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Models are baked by their names in 1.20.1. Changed for Industrial Nexus in 2026-12. */
@Mixin(ModelBakery.ModelBakerImpl.class)
public abstract class AbstractModelBakerImplMixin {
    @Inject(method = "bake", at = @At("RETURN"), cancellable = true)
    public void onBake(final ResourceLocation id, final ModelState state, final CallbackInfoReturnable<BakedModel> cir) {
        if (!id.getNamespace().equals(IdentifierUtil.MOD_ID) || cir.getReturnValue() == null
            || !(((ModelBaker) this).getModel(id) instanceof BlockModel model) || !model.name.startsWith(IdentifierUtil.MOD_ID)) {
            return;
        }
        final BakedModel wrapped = EmissiveModelRegistry.INSTANCE.tryWrapAsEmissiveModel(new ResourceLocation(model.name), cir.getReturnValue());
        if (wrapped != null) {
            cir.setReturnValue(wrapped);
        }
    }
}
