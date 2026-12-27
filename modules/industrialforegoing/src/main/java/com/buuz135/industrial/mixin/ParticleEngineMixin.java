// Written for Industrial Nexus (2026-12).
package com.buuz135.industrial.mixin;

import com.buuz135.industrial.proxy.client.particle.ParticleVex;
import java.util.Map;
import java.util.Queue;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.particle.ParticleRenderType;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Minecraft 1.21.2 has no particles that draw themselves. */
@Mixin(ParticleEngine.class)
public abstract class ParticleEngineMixin {
    @Shadow
    @Final
    private Map<ParticleRenderType, Queue<Particle>> particles;

    @Inject(method = "render*", at = @At("TAIL"))
    private void drawVex(CallbackInfo info) {
        Queue<Particle> custom = particles.get(ParticleRenderType.CUSTOM);
        if (custom == null) return;
        var camera = Minecraft.getInstance().gameRenderer.getMainCamera();
        for (Particle particle : custom) if (particle instanceof ParticleVex vex) vex.draw(camera);
    }
}
