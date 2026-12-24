package industrialnexus.older.of;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.block.SoundType;

public final class SoundType_ {
    private static final SoundEvent NOTHING = new SoundEvent(new ResourceLocation("intentionally_empty"));
    public static final SoundType EMPTY = new SoundType(1, 1, NOTHING, NOTHING, NOTHING, NOTHING, NOTHING);

    private SoundType_() {}
}
