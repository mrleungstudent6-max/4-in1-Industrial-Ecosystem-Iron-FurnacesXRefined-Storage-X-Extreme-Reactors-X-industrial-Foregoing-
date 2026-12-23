package industrialnexus.back;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.Tesselator;
import net.minecraft.client.renderer.texture.TextureManager;
import org.jetbrains.annotations.Nullable;

public interface ParticleBegin { @Nullable BufferBuilder begin(Tesselator tesselator, TextureManager textures); }
