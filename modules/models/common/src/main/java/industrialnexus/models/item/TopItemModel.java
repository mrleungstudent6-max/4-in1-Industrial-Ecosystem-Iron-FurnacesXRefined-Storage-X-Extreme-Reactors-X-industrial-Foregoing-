package industrialnexus.models.item;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.block.model.BakedOverrides;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.function.Function;

/** The model that the game keeps for an item; the one that is shown is an "override" of it. */
public record TopItemModel(ItemModel.Unbaked model) implements UnbakedModel {
    @Override
    public void resolveDependencies(Resolver resolver) {
        model.resolveDependencies(resolver);
    }

    @Override
    public BakedModel bake(ModelBaker baker, Function<Material, TextureAtlasSprite> sprites, ModelState state) {
        return new Baked(new Overrides(baker, model.bake(industrialnexus.models.ModelBaker.of(baker, sprites))));
    }

    private static final class Overrides extends BakedOverrides {
        private final ItemModel model;

        private Overrides(ModelBaker baker, ItemModel model) {
            super(baker, List.of());
            this.model = model;
        }

        @Override
        public BakedModel findOverride(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity owner, int seed) {
            return StackModel.of(model, stack, level, owner, seed);
        }
    }

    private record Baked(BakedOverrides overrides) implements BakedModel {
        private BakedModel shown() {
            return overrides.findOverride(ItemStack.EMPTY, null, null, 0);
        }

        @Override
        public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource random) {
            return shown().getQuads(state, side, random);
        }

        @Override
        public boolean useAmbientOcclusion() {
            return shown().useAmbientOcclusion();
        }

        @Override
        public boolean isGui3d() {
            return shown().isGui3d();
        }

        @Override
        public boolean usesBlockLight() {
            return shown().usesBlockLight();
        }

        @Override
        public boolean isCustomRenderer() {
            return false;
        }

        @Override
        public TextureAtlasSprite getParticleIcon() {
            return shown().getParticleIcon();
        }

        @Override
        public ItemTransforms getTransforms() {
            return shown().getTransforms();
        }
    }
}
