package industrialnexus.neo.neoforge.client.model;

import net.fabricmc.fabric.api.client.renderer.v1.mesh.QuadEmitter;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

/** A model that adds parts to another one. On Fabric the position of the block is only known while quads are emitted. */
public abstract class DelegateBlockStateModel implements BlockStateModel {
    protected final BlockStateModel delegate;

    protected DelegateBlockStateModel(BlockStateModel delegate) { this.delegate = delegate; }

    @Override
    public void collectParts(RandomSource random, List<BlockStateModelPart> parts) { delegate.collectParts(random, parts); }

    public void collectParts(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random, List<BlockStateModelPart> parts) { delegate.collectParts(random, parts); }

    @Override
    public void emitQuads(QuadEmitter emitter, BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random, Predicate<@Nullable Direction> cullTest) {
        List<BlockStateModelPart> parts = new ArrayList<>();
        collectParts(level, pos, state, random, parts);
        for (BlockStateModelPart part : parts) part.emitQuads(emitter, cullTest);
    }

    /** What is added depends on the block entity, so the quads cannot be kept for other blocks. */
    @Override
    public @Nullable Object createGeometryKey(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random) { return null; }

    @Override
    public Material.Baked particleMaterial() { return delegate.particleMaterial(); }

    @Override
    public int materialFlags() { return delegate.materialFlags(); }
}
