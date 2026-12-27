package industrialnexus.models;

import net.fabricmc.fabric.api.renderer.v1.Renderer;
import net.fabricmc.fabric.api.renderer.v1.RendererAccess;
import net.fabricmc.fabric.api.renderer.v1.material.RenderMaterial;
import net.fabricmc.fabric.api.renderer.v1.mesh.QuadEmitter;
import net.fabricmc.fabric.api.util.TriState;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import org.jspecify.annotations.Nullable;

import java.util.function.Predicate;

public record BlockModelPart(BakedModel model) {
    public void emitQuads(QuadEmitter emitter, Predicate<@Nullable Direction> cullTest) {
        Renderer renderer = RendererAccess.INSTANCE.getRenderer();
        RenderMaterial material = renderer.materialFinder().ambientOcclusion(model.useAmbientOcclusion() ? TriState.DEFAULT : TriState.FALSE).find();
        RandomSource random = RandomSource.create();
        for (int i = 0; i <= 6; i++) {
            Direction side = i == 6 ? null : Direction.from3DDataValue(i);
            if (side != null && cullTest.test(side)) continue;
            random.setSeed(42);
            for (BakedQuad quad : model.getQuads(null, side, random)) emitter.fromVanilla(quad, material, side).emit();
        }
    }
}
