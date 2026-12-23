package industrialnexus.back;

import com.mojang.serialization.DataResult;
import java.util.function.Supplier;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.MinecraftServer;
import org.jetbrains.annotations.Nullable;

/** What the rest of this package needs to know about the running game. */
public final class Back {
    public static final org.slf4j.Logger LOGGER = org.slf4j.LoggerFactory.getLogger("Industrial Nexus");
    private static @Nullable RegistryAccess builtIn;
    /** The registries of the world that the client is in. */
    public static volatile Supplier<@Nullable RegistryAccess> client = () -> null;
    public static volatile @Nullable MinecraftServer server;

    private Back() {}

    public static RegistryAccess registries() {
        MinecraftServer running = server;
        if (running != null) return running.registryAccess();
        RegistryAccess there = client.get();
        if (there != null) return there;
        if (builtIn == null) builtIn = RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY);
        return builtIn;
    }

    public static RegistryAccess access(HolderLookup.@Nullable Provider provider) { return provider instanceof RegistryAccess access ? access : registries(); }

    public static <T> T orThrow(DataResult<T> result) {
        return result.getOrThrow(false, message -> {});
    }
}
