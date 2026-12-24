package industrialnexus.older.of;

import industrialnexus.older.SpriteContents;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;

public final class TextureAtlasSprite_ {
    private TextureAtlasSprite_() {}

    public static SpriteContents contents(TextureAtlasSprite sprite) { return new SpriteContents(sprite); }

    public static ResourceLocation atlasLocation(TextureAtlasSprite sprite) { return sprite.atlas().location(); }
}
