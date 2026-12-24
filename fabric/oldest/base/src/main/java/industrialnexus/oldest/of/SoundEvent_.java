package industrialnexus.oldest.of;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;

public final class SoundEvent_ {
    private SoundEvent_() {}

    public static SoundEvent make(ResourceLocation id, float range) { return new SoundEvent(id); }
}
