package industrialnexus.oldest.of;

import java.util.Random;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;

public final class SimpleSoundInstance_ {
    private SimpleSoundInstance_() {}

    public static SimpleSoundInstance make(SoundEvent sound, SoundSource source, float volume, float pitch, Random random, BlockPos pos) { return new SimpleSoundInstance(sound, source, volume, pitch, pos); }
}
