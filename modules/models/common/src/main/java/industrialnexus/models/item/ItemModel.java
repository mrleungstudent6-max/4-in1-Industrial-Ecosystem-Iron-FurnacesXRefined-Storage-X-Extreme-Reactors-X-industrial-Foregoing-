package industrialnexus.models.item;

import com.mojang.serialization.MapCodec;
import industrialnexus.models.ModelBaker;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

/** Decides what an item shows. The files in the "items" folder name these; this version of the game has nothing like it. */
public interface ItemModel {
    void update(ItemStackRenderState output, ItemStack stack, ItemModelResolver resolver, ItemDisplayContext context, @Nullable ClientLevel level, @Nullable LivingEntity owner, int seed);

    /** The model of the game that shows all of this item, or null if there is more to it. */
    default @Nullable BakedModel simple(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity owner, int seed) {
        return null;
    }

    interface Unbaked {
        MapCodec<? extends Unbaked> type();

        ItemModel bake(ModelBaker baker);

        void resolveDependencies(UnbakedModel.Resolver resolver);
    }
}
