package industrialnexus.older;

import com.mojang.blaze3d.platform.NativeImage;
import java.util.stream.IntStream;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;

/** The picture of a sprite, which is a part of the sprite itself here. */
public final class SpriteContents {
    public final NativeImage originalImage;
    private final TextureAtlasSprite sprite;

    public SpriteContents(TextureAtlasSprite sprite) {
        this.sprite = sprite;
        this.originalImage = sprite.mainImage[0];
    }

    public ResourceLocation name() { return sprite.getName(); }

    public int width() { return sprite.getWidth(); }

    public int height() { return sprite.getHeight(); }

    public IntStream getUniqueFrames() { return sprite.getUniqueFrames(); }
}
