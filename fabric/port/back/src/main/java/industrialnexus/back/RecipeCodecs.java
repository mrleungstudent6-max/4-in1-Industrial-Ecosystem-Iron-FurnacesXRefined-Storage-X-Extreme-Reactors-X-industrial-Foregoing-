package industrialnexus.back;

import com.mojang.serialization.MapCodec;

/** How the serializers of the modules read and write. */
public interface RecipeCodecs {
    MapCodec codec();

    StreamCodec streamCodec();
}
