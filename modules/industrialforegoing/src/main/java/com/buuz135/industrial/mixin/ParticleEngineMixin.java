// Written for Industrial Nexus (2026-12).
package com.buuz135.industrial.mixin;

import com.buuz135.industrial.proxy.client.particle.ParticleVex;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.particle.ParticleGroup;
import net.minecraft.client.particle.ParticleRenderType;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The mod loaders have no event for particle groups in Minecraft 1.21.9. */
@Mixin(ParticleEngine.class)
public abstract class ParticleEngineMixin {
    @Shadow
    @Final
    @Mutable
    private static List<ParticleRenderType> RENDER_ORDER;

    @Inject(method = "<clinit>", at = @At("TAIL"))
    private static void addGroup(CallbackInfo info) {
        List<ParticleRenderType> order = new ArrayList<>(RENDER_ORDER);
        order.add(ParticleVex.RENDER);
        RENDER_ORDER = order;
    }

    @Inject(method = "createParticleGroup", at = @At("HEAD"), cancellable = true)
    private void createGroup(ParticleRenderType type, CallbackInfoReturnable<ParticleGroup<?>> info) {
        if (type == ParticleVex.RENDER) info.setReturnValue(new ParticleVex.Group((ParticleEngine) (Object) this));
    }
}
