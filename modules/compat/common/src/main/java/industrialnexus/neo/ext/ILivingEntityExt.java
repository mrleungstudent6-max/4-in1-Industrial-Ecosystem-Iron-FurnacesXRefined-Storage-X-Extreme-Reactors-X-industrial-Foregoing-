package industrialnexus.neo.ext;

import industrialnexus.neo.neoforge.common.EffectCure;
import industrialnexus.neo.neoforge.common.EffectCures;
import net.minecraft.world.entity.LivingEntity;

/** Methods that NeoForge adds to living entities. */
public interface ILivingEntityExt {
    /** The bundled mods only ask for milk, which takes every effect away in vanilla. */
    default boolean removeEffectsCuredBy(EffectCure cure) { return cure == EffectCures.MILK && ((LivingEntity) this).removeAllEffects(); }
}
