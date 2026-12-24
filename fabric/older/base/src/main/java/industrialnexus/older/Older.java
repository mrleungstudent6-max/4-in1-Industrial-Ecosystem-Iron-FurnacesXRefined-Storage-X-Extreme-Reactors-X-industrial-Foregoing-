package industrialnexus.older;

import java.util.function.Supplier;
import net.minecraft.core.RegistryAccess;
import org.jetbrains.annotations.Nullable;

/** What the rest of this package needs to know about the running game. */
public final class Older {
    public static final org.slf4j.Logger LOGGER = org.slf4j.LoggerFactory.getLogger("Industrial Nexus");
    /** The registries of the world that is played. */
    public static volatile Supplier<@Nullable RegistryAccess> registries = () -> null;

    private Older() {}

    public static RegistryAccess registries() {
        RegistryAccess there = registries.get();
        return there != null ? there : RegistryAccess.BUILTIN.get();
    }
}
