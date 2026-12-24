package industrialnexus.neo.api.distmarker;

import java.lang.annotation.*;

@Retention(RetentionPolicy.RUNTIME)
public @interface OnlyIn {
    Dist value();
}
