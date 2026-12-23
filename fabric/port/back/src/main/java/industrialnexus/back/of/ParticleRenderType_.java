package industrialnexus.back.of;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.Tesselator;
import industrialnexus.back.ParticleBegin;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.renderer.texture.TextureManager;

public final class ParticleRenderType_ {
    private ParticleRenderType_() {}

    public static BufferBuilder begin(ParticleRenderType type, Tesselator tesselator, TextureManager textures) {
        type.begin(tesselator.getBuilder(), textures);
        return tesselator.getBuilder();
    }

    public static void impl_begin(ParticleRenderType type, BufferBuilder builder, TextureManager textures) { ((ParticleBegin) type).begin(Tesselator.getInstance(), textures); }

    public static void impl_end(ParticleRenderType type, Tesselator tesselator) { if (tesselator.getBuilder().building()) tesselator.end(); }
}
