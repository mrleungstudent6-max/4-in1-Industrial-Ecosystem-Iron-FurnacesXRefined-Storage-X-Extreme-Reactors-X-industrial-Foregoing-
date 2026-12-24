package industrialnexus.neo.fabric.client;

import industrialnexus.neo.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderHandler;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.material.FluidState;
import org.jspecify.annotations.Nullable;

/** NeoForge lets a fluid name its textures and its tint. */
final class FluidLook implements FluidRenderHandler {
    private final IClientFluidTypeExtensions look;
    private TextureAtlasSprite[] sprites = new TextureAtlasSprite[2];

    FluidLook(IClientFluidTypeExtensions look) { this.look = look; }

    @Override
    public TextureAtlasSprite[] getFluidSprites(@Nullable BlockAndTintGetter level, @Nullable BlockPos pos, FluidState state) { return sprites; }

    @Override
    public void reloadTextures(TextureAtlas atlas) {
        var overlay = look.getOverlayTexture();
        TextureAtlasSprite still = atlas.getSprite(look.getStillTexture()), flowing = atlas.getSprite(look.getFlowingTexture());
        sprites = overlay == null ? new TextureAtlasSprite[] {still, flowing} : new TextureAtlasSprite[] {still, flowing, atlas.getSprite(overlay)};
    }

    @Override
    public int getFluidColor(@Nullable BlockAndTintGetter level, @Nullable BlockPos pos, FluidState state) { return level == null || pos == null ? look.getTintColor() : look.getTintColor(state, level, pos); }
}
