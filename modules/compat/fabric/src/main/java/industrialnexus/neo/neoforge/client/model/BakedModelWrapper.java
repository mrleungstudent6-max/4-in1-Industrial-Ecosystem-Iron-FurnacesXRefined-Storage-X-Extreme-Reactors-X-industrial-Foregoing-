package industrialnexus.neo.neoforge.client.model;

import industrialnexus.neo.neoforge.client.model.data.ModelData;
import java.util.List;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.renderer.v1.RendererAccess;
import net.fabricmc.fabric.api.renderer.v1.material.RenderMaterial;
import net.fabricmc.fabric.api.renderer.v1.model.FabricBakedModel;
import net.fabricmc.fabric.api.renderer.v1.model.ModelHelper;
import net.fabricmc.fabric.api.renderer.v1.render.RenderContext;
import net.fabricmc.fabric.api.util.TriState;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/** A model that adds something to another one, which depends on the block entity. */
public abstract class BakedModelWrapper<T extends BakedModel> implements BakedModel, FabricBakedModel {
    protected final T originalModel;

    public BakedModelWrapper(T originalModel) { this.originalModel = originalModel; }

    @Override
    public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource random) { return originalModel.getQuads(state, side, random); }
    @Override
    public boolean useAmbientOcclusion() { return originalModel.useAmbientOcclusion(); }
    @Override
    public boolean isGui3d() { return originalModel.isGui3d(); }
    @Override
    public boolean usesBlockLight() { return originalModel.usesBlockLight(); }
    @Override
    public boolean isCustomRenderer() { return originalModel.isCustomRenderer(); }
    @Override
    public TextureAtlasSprite getParticleIcon() { return originalModel.getParticleIcon(); }
    @Override
    public ItemTransforms getTransforms() { return originalModel.getTransforms(); }
    @Override
    public ItemOverrides getOverrides() { return originalModel.getOverrides(); }

    /** The renderer has to ask with the block, so that the data of its block entity is known. */
    @Override
    public boolean isVanillaAdapter() { return false; }

    @Override
    public void emitBlockQuads(BlockAndTintGetter level, BlockState state, BlockPos pos, Supplier<RandomSource> random, RenderContext context) {
        ModelData data = level.getBlockEntityRenderData(pos) instanceof ModelData known ? known : ModelData.EMPTY;
        RenderMaterial material = RendererAccess.INSTANCE.getRenderer().materialFinder().ambientOcclusion(useAmbientOcclusion() ? TriState.DEFAULT : TriState.FALSE).find();
        for (int i = 0; i <= ModelHelper.NULL_FACE_ID; i++) {
            Direction side = ModelHelper.faceFromIndex(i);
            if (context.isFaceCulled(side)) continue;
            for (BakedQuad quad : getQuads(state, side, random.get(), data, null)) context.getEmitter().fromVanilla(quad, material, side).emit();
        }
    }
}
