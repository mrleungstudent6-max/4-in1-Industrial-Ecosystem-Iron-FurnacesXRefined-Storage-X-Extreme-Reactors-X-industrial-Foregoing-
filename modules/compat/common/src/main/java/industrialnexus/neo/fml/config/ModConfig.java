package industrialnexus.neo.fml.config;

import com.electronwill.nightconfig.core.CommentedConfig;
import com.electronwill.nightconfig.toml.TomlFormat;
import com.mojang.logging.LogUtils;
import industrialnexus.neo.fml.ModContainer;
import industrialnexus.neo.fml.event.config.ModConfigEvent;
import industrialnexus.neo.platform.Services;
import org.slf4j.Logger;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;

/** One configuration file. Written for Industrial Nexus: files are read at startup, server files when a world starts. */
public final class ModConfig {
    public enum Type {
        COMMON, CLIENT, SERVER, STARTUP;

        /** The types of which the server sends its values to the players. */
        public static final Set<Type> SYNCED = Set.of(SERVER);

        public String extension() { return name().toLowerCase(Locale.ROOT); }
    }

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final List<ModConfig> ALL = new ArrayList<>();
    private final Type type;
    private final IConfigSpec spec;
    private final ModContainer container;
    private final String fileName;
    private Loaded loaded;

    public ModConfig(Type type, IConfigSpec spec, ModContainer container, String fileName) {
        this.type = type;
        this.spec = spec;
        this.container = container;
        this.fileName = fileName;
    }

    public Type getType() { return type; }

    public IConfigSpec getSpec() { return spec; }

    public String getFileName() { return fileName; }

    public String getModId() { return container.getModId(); }

    public IConfigSpec.ILoadedConfig getLoadedConfig() { return loaded; }

    public static List<ModConfig> all() { return List.copyOf(ALL); }

    public static void register(ModConfig config) {
        if (config.spec.isEmpty()) return;
        config.spec.validateSpec(config);
        ALL.add(config);
        if (config.type == Type.STARTUP) config.load(null);
    }

    /** Loads all files of a type; {@code remote} holds the values that the server sent, by file name. */
    public static void loadAll(Type type) { ALL.stream().filter(c -> c.type == type).forEach(c -> c.load(null)); }

    public static void unloadAll(Type type) {
        for (ModConfig config : ALL) {
            if (config.type != type || config.loaded == null) continue;
            config.container.getEventBus().post(new ModConfigEvent.Unloading(config));
            config.loaded = null;
            config.spec.acceptConfig(null);
        }
    }

    public static void acceptRemote(String fileName, String text) {
        ALL.stream().filter(c -> c.type == Type.SERVER && c.fileName.equals(fileName)).forEach(c -> c.load(text));
    }

    /** The values in the form in which they are sent to players. */
    public String write() { return TomlFormat.instance().createWriter().writeToString(loaded.config); }

    private Path path() { return Services.PLATFORM.configDir().resolve(fileName); }

    private void load(String remote) {
        CommentedConfig config = TomlFormat.newConfig(LinkedHashMap::new);
        Path path = path();
        boolean broken = false;
        try {
            String text = remote != null ? remote : Files.exists(path) ? Files.readString(path) : "";
            TomlFormat.instance().createParser().parse(text, config, com.electronwill.nightconfig.core.io.ParsingMode.REPLACE);
        } catch (Exception e) {
            broken = true;
            LOGGER.error("Cannot read the configuration {}; the defaults are used", path, e);
            config = TomlFormat.newConfig(LinkedHashMap::new);
        }
        boolean first = loaded == null;
        loaded = new Loaded(config, remote != null);
        if (!spec.isCorrect(config)) {
            if (broken) keepCopy(path);
            spec.correct(config);
            loaded.save();
        }
        spec.acceptConfig(loaded);
        container.getEventBus().post(first ? new ModConfigEvent.Loading(this) : new ModConfigEvent.Reloading(this));
    }

    private static void keepCopy(Path path) {
        try {
            Files.copy(path, path.resolveSibling(path.getFileName() + ".bak"), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            LOGGER.warn("Cannot keep a copy of {}", path, e);
        }
    }

    private final class Loaded implements IConfigSpec.ILoadedConfig {
        private final CommentedConfig config;
        private final boolean remote;

        private Loaded(CommentedConfig config, boolean remote) {
            this.config = config;
            this.remote = remote;
        }

        @Override
        public CommentedConfig config() { return config; }

        @Override
        public void save() {
            if (remote) return;
            try {
                Files.createDirectories(path().getParent());
                Files.writeString(path(), TomlFormat.instance().createWriter().writeToString(config));
            } catch (IOException e) {
                LOGGER.error("Cannot write the configuration {}", path(), e);
            }
        }
    }
}
