package industrialnexus.neo.fml;

import industrialnexus.neo.bus.SimpleEventBus;
import industrialnexus.neo.bus.api.IEventBus;
import industrialnexus.neo.fml.config.IConfigSpec;
import industrialnexus.neo.fml.config.ModConfig;
import industrialnexus.neo.neoforgespi.language.IModInfo;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;

public final class ModContainer {
    private final IModInfo info;
    private final IEventBus eventBus = new SimpleEventBus();
    private final Map<Class<?>, Supplier<?>> extensions = new HashMap<>();

    public ModContainer(IModInfo info) { this.info = info; }

    public String getModId() { return info.getModId(); }

    public String getNamespace() { return info.getModId(); }

    public IModInfo getModInfo() { return info; }

    public IEventBus getEventBus() { return eventBus; }

    public void registerConfig(ModConfig.Type type, IConfigSpec spec) {
        registerConfig(type, spec, getModId() + "-" + type.extension() + ".toml");
    }

    public void registerConfig(ModConfig.Type type, IConfigSpec spec, String fileName) {
        ModConfig.register(new ModConfig(type, spec, this, fileName));
    }

    public <T> void registerExtensionPoint(Class<T> point, T extension) { extensions.put(point, () -> extension); }

    public <T> void registerExtensionPoint(Class<T> point, Supplier<T> extension) { extensions.put(point, extension); }

    public <T> Optional<T> getCustomExtension(Class<T> point) {
        return Optional.ofNullable(extensions.get(point)).map(s -> point.cast(s.get()));
    }
}
