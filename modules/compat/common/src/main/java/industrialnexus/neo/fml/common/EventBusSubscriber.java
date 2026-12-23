package industrialnexus.neo.fml.common;

import industrialnexus.neo.api.distmarker.Dist;

import java.lang.annotation.*;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface EventBusSubscriber {
    Dist[] value() default { Dist.CLIENT, Dist.DEDICATED_SERVER };

    String modid() default "";

    /** Where the listeners go follows from their events. */
    Bus bus() default Bus.GAME;

    enum Bus { GAME, MOD }
}
