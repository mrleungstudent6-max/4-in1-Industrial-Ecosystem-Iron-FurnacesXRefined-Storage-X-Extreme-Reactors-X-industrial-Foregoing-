package industrialnexus.back;

import industrialnexus.older.OlderClient;
import industrialnexus.older.OlderMain;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;

/** What the layer for Forge has to start here. */
public final class BackMain {
    private BackMain() {}

    public static void init() {
        var bus = FMLJavaModLoadingContext.get().getModEventBus();
        OlderMain.init(bus);
        if (FMLEnvironment.dist.isClient()) OlderClient.init(bus);
        Components.init();
    }

    /** When the registries of the game are open. */
    public static void register() { CopyName.init(); }
}
