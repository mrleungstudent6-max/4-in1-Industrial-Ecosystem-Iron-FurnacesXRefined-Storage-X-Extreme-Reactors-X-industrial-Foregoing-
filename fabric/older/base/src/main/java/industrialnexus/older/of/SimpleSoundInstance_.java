package industrialnexus.older.of;

import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;

public final class SimpleSoundInstance_ {
    private SimpleSoundInstance_() {}

    public static SimpleSoundInstance forUI(Holder sound, float pitch) { return SimpleSoundInstance.forUI((SoundEvent) sound.value(), pitch); }
}
