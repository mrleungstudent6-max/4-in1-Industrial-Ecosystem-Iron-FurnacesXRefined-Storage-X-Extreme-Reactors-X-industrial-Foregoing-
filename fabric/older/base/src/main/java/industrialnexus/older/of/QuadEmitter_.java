package industrialnexus.older.of;

import net.fabricmc.fabric.api.renderer.v1.material.RenderMaterial;
import net.fabricmc.fabric.api.renderer.v1.mesh.QuadEmitter;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.core.Direction;
import org.jetbrains.annotations.Nullable;

public final class QuadEmitter_ {
    private QuadEmitter_() {}

    public static QuadEmitter fromVanilla(QuadEmitter emitter, BakedQuad quad, RenderMaterial material, @Nullable Direction side) {
        emitter.fromVanilla(quad, material, side);
        return emitter;
    }
}
