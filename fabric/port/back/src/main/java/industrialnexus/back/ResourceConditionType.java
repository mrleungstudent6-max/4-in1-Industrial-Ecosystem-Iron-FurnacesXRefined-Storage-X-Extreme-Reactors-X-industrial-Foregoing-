package industrialnexus.back;

import com.mojang.serialization.MapCodec;
import net.minecraft.resources.ResourceLocation;

public record ResourceConditionType<T extends ResourceCondition>(ResourceLocation id, MapCodec<T> codec) {
    public static <T extends ResourceCondition> ResourceConditionType<T> create(ResourceLocation id, MapCodec<T> codec) { return new ResourceConditionType<>(id, codec); }
}
