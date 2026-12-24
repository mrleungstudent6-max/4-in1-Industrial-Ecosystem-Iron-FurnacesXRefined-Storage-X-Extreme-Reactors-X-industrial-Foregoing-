package industrialnexus.oldest.of;

import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.block.OreBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;

public final class DropExperienceBlock_ {
    private DropExperienceBlock_() {}

    public static OreBlock make(BlockBehaviour.Properties properties, IntProvider experience) { return new OreBlock(properties, UniformInt.of(experience.getMinValue(), experience.getMaxValue())); }
}
