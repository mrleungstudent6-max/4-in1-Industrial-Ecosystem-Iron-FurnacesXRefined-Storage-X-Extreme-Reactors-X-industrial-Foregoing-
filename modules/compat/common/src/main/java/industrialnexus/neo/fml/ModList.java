package industrialnexus.neo.fml;

import industrialnexus.neo.neoforgespi.language.IModInfo;
import industrialnexus.neo.neoforgespi.language.ModFileScanData;
import industrialnexus.neo.platform.Platform;
import industrialnexus.neo.platform.Services;

import java.util.*;

public final class ModList {
    private static final ModList INSTANCE = new ModList();
    private final Map<String, ModFile> files = new LinkedHashMap<>();
    private final Map<String, ModContainer> containers = new LinkedHashMap<>();
    private final List<IModInfo> mods = new ArrayList<>();

    private record Info(String getModId, String getDisplayName, IModInfo.ModVersion getVersion, IModInfo.ModConfig getConfig) implements IModInfo {}

    /** A mod that this layer loads. */
    public record ModFile(ModFileScanData scan) {
        public ModFile getFile() { return this; }

        public ModFileScanData getScanResult() { return scan; }
    }

    private ModList() {
        for (Platform.ModInfo mod : Services.PLATFORM.mods()) {
            IModInfo info = new Info(mod.id(), mod.name(), new IModInfo.ModVersion(mod.version()), new IModInfo.ModConfig(mod.authors()));
            mods.add(info);
            if (!mod.nexus()) continue;
            files.put(mod.id(), new ModFile(ModScanner.scan(mod.roots())));
            containers.put(mod.id(), new ModContainer(info));
        }
    }

    public static ModList get() { return INSTANCE; }

    public boolean isLoaded(String id) { return Services.PLATFORM.isModLoaded(id); }

    public List<IModInfo> getMods() { return mods; }

    public Optional<ModContainer> getModContainerById(String id) { return Optional.ofNullable(containers.get(id)); }

    public ModFile getModFileById(String id) { return files.get(id); }

    public List<ModFileScanData> getAllScanData() { return files.values().stream().map(ModFile::scan).toList(); }

    public Collection<ModContainer> containers() { return containers.values(); }
}
