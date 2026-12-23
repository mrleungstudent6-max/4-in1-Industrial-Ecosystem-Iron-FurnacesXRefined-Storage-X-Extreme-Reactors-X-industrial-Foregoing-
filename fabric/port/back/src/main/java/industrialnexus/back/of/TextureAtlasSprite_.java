package industrialnexus.back.of;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;

public final class TextureAtlasSprite_ {
    private TextureAtlasSprite_() {}

    // The game counted from 0 to 16 here.
    public static float getU(TextureAtlasSprite sprite, float at) { return sprite.getU(at * 16d); }

    public static float getV(TextureAtlasSprite sprite, float at) { return sprite.getV(at * 16d); }
}
