package industrialnexus.neo.ext;

import industrialnexus.neo.neoforge.common.SoundAction;
import net.minecraft.sounds.SoundEvent;
import org.jspecify.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

public final class ExtraFluidProperties {
    public static final ExtraFluidProperties NONE = new ExtraFluidProperties();
    public @Nullable String descriptionId;
    public int light;
    public final Map<SoundAction, SoundEvent> sounds = new HashMap<>();
}
