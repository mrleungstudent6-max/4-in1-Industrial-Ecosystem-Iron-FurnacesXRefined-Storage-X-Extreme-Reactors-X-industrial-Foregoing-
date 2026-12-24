package industrialnexus.oldest;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.dimension.DimensionType;

public final class BuiltinDimensionTypes {
    public static final ResourceKey<DimensionType> OVERWORLD = DimensionType.OVERWORLD_LOCATION, NETHER = DimensionType.NETHER_LOCATION, END = DimensionType.END_LOCATION;

    private BuiltinDimensionTypes() {}
}
