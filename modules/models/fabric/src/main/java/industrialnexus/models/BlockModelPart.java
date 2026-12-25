package industrialnexus.models;

import net.fabricmc.fabric.api.renderer.v1.mesh.QuadEmitter;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.EmptyBlockAndTintGetter;
import net.minecraft.world.level.block.Blocks;
import org.jspecify.annotations.Nullable;

import java.util.function.Predicate;

public record BlockModelPart(BakedModel model) {
    public void emitQuads(QuadEmitter emitter, Predicate<@Nullable Direction> cullTest) {
        model.emitBlockQuads(emitter, EmptyBlockAndTintGetter.INSTANCE, Blocks.AIR.defaultBlockState(), BlockPos.ZERO, () -> RandomSource.create(42L), cullTest);
    }
}
