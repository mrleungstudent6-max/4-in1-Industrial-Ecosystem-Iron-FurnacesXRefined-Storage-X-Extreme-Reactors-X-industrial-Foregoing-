package industrialnexus.older.of;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;

public final class SoundEvent_ {
    private SoundEvent_() {}

    public static SoundEvent createFixedRangeEvent(ResourceLocation id, float range) { return new SoundEvent(id, range); }

    public static SoundEvent createVariableRangeEvent(ResourceLocation id) { return new SoundEvent(id); }
}
