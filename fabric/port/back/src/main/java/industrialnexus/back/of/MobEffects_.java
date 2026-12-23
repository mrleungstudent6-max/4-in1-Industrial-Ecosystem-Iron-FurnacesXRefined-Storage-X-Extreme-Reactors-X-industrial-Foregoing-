package industrialnexus.back.of;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;

public final class MobEffects_ {
    public static final Holder ABSORPTION = of(MobEffects.ABSORPTION);
    public static final Holder BLINDNESS = of(MobEffects.BLINDNESS);
    public static final Holder CONFUSION = of(MobEffects.CONFUSION);
    public static final Holder DIG_SPEED = of(MobEffects.DIG_SPEED);
    public static final Holder LEVITATION = of(MobEffects.LEVITATION);
    public static final Holder MOVEMENT_SLOWDOWN = of(MobEffects.MOVEMENT_SLOWDOWN);
    public static final Holder MOVEMENT_SPEED = of(MobEffects.MOVEMENT_SPEED);
    public static final Holder POISON = of(MobEffects.POISON);
    public static final Holder SATURATION = of(MobEffects.SATURATION);
    public static final Holder WITHER = of(MobEffects.WITHER);

    private MobEffects_() {}

    private static Holder of(MobEffect effect) { return BuiltInRegistries.MOB_EFFECT.wrapAsHolder(effect); }
}
