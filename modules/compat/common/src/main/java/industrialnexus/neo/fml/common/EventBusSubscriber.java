package industrialnexus.neo.fml.common;

import industrialnexus.neo.api.distmarker.Dist;

import java.lang.annotation.*;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface EventBusSubscriber {
    Dist[] value() default { Dist.CLIENT, Dist.DEDICATED_SERVER };

    String modid() default "";

    /** Not used: every event goes to the bus it belongs to. */
    Bus bus() default Bus.GAME;

    enum Bus { GAME, MOD }
}
