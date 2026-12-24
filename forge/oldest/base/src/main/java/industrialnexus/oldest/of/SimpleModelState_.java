package industrialnexus.oldest.of;

import com.mojang.math.Transformation;
import net.minecraft.client.resources.model.ModelState;

public final class SimpleModelState_ {
    private SimpleModelState_() {}

    public static ModelState make(Transformation turned, boolean locked) {
        return new ModelState() {
            @Override
            public Transformation getRotation() { return turned; }

            @Override
            public boolean isUvLocked() { return locked; }
        };
    }
}
