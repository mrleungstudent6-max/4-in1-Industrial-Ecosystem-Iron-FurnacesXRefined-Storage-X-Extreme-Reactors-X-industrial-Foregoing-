package industrialnexus.neo.fml.loading;

import industrialnexus.neo.api.distmarker.Dist;

public final class FMLLoader {
    private static final FMLLoader INSTANCE = new FMLLoader();

    private FMLLoader() {}

    public static FMLLoader getCurrent() { return INSTANCE; }

    public boolean isProduction() { return FMLEnvironment.isProduction(); }

    public Dist getDist() { return FMLEnvironment.getDist(); }
}
