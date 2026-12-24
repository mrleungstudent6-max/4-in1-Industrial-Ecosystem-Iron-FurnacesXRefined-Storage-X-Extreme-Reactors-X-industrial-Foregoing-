package industrialnexus.older.of;

import industrialnexus.older.HolderOwner;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;

public final class Holder_ {
    private Holder_() {}

    public static boolean canSerializeIn(Holder holder, HolderOwner owner) { return true; }

    @SuppressWarnings("unchecked")
    public static boolean impl_isValidInRegistry(Holder holder, Registry registry) { return registry.getResourceKey(holder.value()).isPresent(); }
}
