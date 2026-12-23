package industrialnexus.back.of;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;

public final class MobEffectInstance_ {
    private MobEffectInstance_() {}

    public static MobEffectInstance make(Holder effect, int duration, int amplifier) { return new MobEffectInstance((MobEffect) effect.value(), duration, amplifier); }

    public static Holder getEffect(MobEffectInstance instance) { return BuiltInRegistries.MOB_EFFECT.wrapAsHolder(instance.getEffect()); }
}
