package industrialnexus.models.item;

import com.mojang.serialization.MapCodec;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

/** A number of an item; the model with the highest limit that it reaches is shown. */
public interface RangeSelectItemModelProperty {
    float get(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity owner, int seed);

    MapCodec<? extends RangeSelectItemModelProperty> type();
}
