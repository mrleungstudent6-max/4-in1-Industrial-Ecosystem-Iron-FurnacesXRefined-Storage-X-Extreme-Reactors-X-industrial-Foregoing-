package industrialnexus.neo.fml.loading;

import industrialnexus.neo.api.distmarker.Dist;
import industrialnexus.neo.platform.Services;

public final class FMLEnvironment {
    public static final Dist dist = getDist();
    public static final boolean production = isProduction();

    private FMLEnvironment() {}

    public static Dist getDist() { return Services.PLATFORM.isClient() ? Dist.CLIENT : Dist.DEDICATED_SERVER; }

    public static boolean isProduction() { return !Services.PLATFORM.isDevelopment(); }
}
