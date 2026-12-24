package industrialnexus.older.of;

import net.minecraft.core.RegistryAccess;

public final class RegistryAccess_ {
    public static final RegistryAccess.Frozen EMPTY = new RegistryAccess.ImmutableRegistryAccess(java.util.Map.of()).freeze();

    private RegistryAccess_() {}

    public static RegistryAccess.Frozen fromRegistryOfRegistries(net.minecraft.core.Registry registries) { return RegistryAccess.BUILTIN.get(); }
}
