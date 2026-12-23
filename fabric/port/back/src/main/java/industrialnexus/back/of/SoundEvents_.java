package industrialnexus.back.of;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;

public final class SoundEvents_ {
    public static final Holder TRIDENT_RIPTIDE_1 = of(SoundEvents.TRIDENT_RIPTIDE_1);
    public static final Holder TRIDENT_RIPTIDE_2 = of(SoundEvents.TRIDENT_RIPTIDE_2);
    public static final Holder TRIDENT_RIPTIDE_3 = of(SoundEvents.TRIDENT_RIPTIDE_3);
    public static final Holder TRIDENT_THROW = of(SoundEvents.TRIDENT_THROW);
    public static final Holder TRIDENT_THUNDER = of(SoundEvents.TRIDENT_THUNDER);

    private SoundEvents_() {}

    private static Holder of(SoundEvent sound) { return BuiltInRegistries.SOUND_EVENT.wrapAsHolder(sound); }
}
