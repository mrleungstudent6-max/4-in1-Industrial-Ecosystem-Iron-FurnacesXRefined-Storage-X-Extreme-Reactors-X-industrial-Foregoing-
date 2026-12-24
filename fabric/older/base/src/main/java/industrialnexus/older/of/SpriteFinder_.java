package industrialnexus.older.of;

import net.fabricmc.fabric.api.renderer.v1.mesh.QuadView;
import net.fabricmc.fabric.api.renderer.v1.model.SpriteFinder;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;

public final class SpriteFinder_ {
    private SpriteFinder_() {}

    public static TextureAtlasSprite find(SpriteFinder finder, QuadView quad) { return finder.find(quad, 0); }
}
