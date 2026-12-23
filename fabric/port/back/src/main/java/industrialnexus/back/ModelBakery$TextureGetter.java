package industrialnexus.back;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelResourceLocation;

@FunctionalInterface
public interface ModelBakery$TextureGetter { TextureAtlasSprite get(ModelResourceLocation model, Material material); }
