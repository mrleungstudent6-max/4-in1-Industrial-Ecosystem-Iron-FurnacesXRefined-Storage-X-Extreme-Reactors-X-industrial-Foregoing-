package industrialnexus.older.of;

import net.fabricmc.fabric.api.renderer.v1.material.MaterialFinder;
import net.fabricmc.fabric.api.util.TriState;

public final class MaterialFinder_ {
    private MaterialFinder_() {}

    public static MaterialFinder ambientOcclusion(MaterialFinder finder, TriState mode) { return finder.disableAo(0, mode == TriState.FALSE); }
}
