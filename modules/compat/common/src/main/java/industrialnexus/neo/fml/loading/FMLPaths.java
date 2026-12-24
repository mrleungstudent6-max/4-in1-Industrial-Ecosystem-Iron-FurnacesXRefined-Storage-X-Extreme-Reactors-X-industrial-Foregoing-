package industrialnexus.neo.fml.loading;

import industrialnexus.neo.platform.Services;

import java.nio.file.Path;

public enum FMLPaths {
    CONFIGDIR, GAMEDIR;

    public Path get() { return this == CONFIGDIR ? Services.PLATFORM.configDir() : Services.PLATFORM.gameDir(); }
}
