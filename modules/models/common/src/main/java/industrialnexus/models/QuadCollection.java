package industrialnexus.models;

import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;

import java.util.ArrayList;
import java.util.List;

public record QuadCollection(List<BakedQuad> getAll) {
    static QuadCollection of(BakedModel model) {
        RandomSource random = RandomSource.create(42L);
        List<BakedQuad> quads = new ArrayList<>(model.getQuads(null, null, random));
        for (Direction side : Direction.values()) quads.addAll(model.getQuads(null, side, random));
        return new QuadCollection(List.copyOf(quads));
    }
}
