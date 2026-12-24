package industrialnexus.neo.fml;

import industrialnexus.neo.api.distmarker.Dist;
import industrialnexus.neo.bus.api.Event;
import industrialnexus.neo.bus.api.IEventBus;
import industrialnexus.neo.bus.SimpleEventBus;
import industrialnexus.neo.fml.common.EventBusSubscriber;
import industrialnexus.neo.fml.common.Mod;
import industrialnexus.neo.fml.config.ModConfig;
import industrialnexus.neo.fml.event.IModBusEvent;
import industrialnexus.neo.fml.event.lifecycle.*;
import industrialnexus.neo.fml.loading.FMLEnvironment;
import industrialnexus.neo.neoforge.capabilities.CapabilityHooks;
import industrialnexus.neo.neoforge.common.NeoForge;
import industrialnexus.neo.neoforge.common.NeoForgeMod;
import industrialnexus.neo.neoforge.network.event.RegisterPayloadHandlersEvent;
import industrialnexus.neo.neoforge.registries.NewRegistryEvent;
import industrialnexus.neo.neoforge.registries.RegisterEvent;
import industrialnexus.neo.neoforgespi.language.ModFileScanData.AnnotationData;
import industrialnexus.neo.platform.Services;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import org.objectweb.asm.Type;

import java.lang.reflect.*;
import java.util.*;
import java.util.function.Consumer;

/** Makes the bundled mods and leads them through the same steps as NeoForge does. */
public final class ModLoader {
    private static final IEventBus INTERNAL = new SimpleEventBus();
    private static boolean loaded;

    private ModLoader() {}

    /** Everything up to the registration of content, for loaders that do it all at once. */
    public static synchronized void load() {
        if (loaded) return;
        loaded = true;
        construct();
        registerAll();
        setup();
    }

    public static void construct() {
        industrialnexus.neo.neoforge.registries.NeoForgeRegistries.init();
        NeoForgeMod.register(INTERNAL);
        for (ModContainer container : ModList.get().containers()) with(container, () -> construct(container));
    }

    public static void registerAll() {
        NewRegistryEvent registries = new NewRegistryEvent();
        post(registries);
        List<Registry<?>> order = new ArrayList<>(List.of(BuiltInRegistries.DATA_COMPONENT_TYPE, BuiltInRegistries.FLUID, BuiltInRegistries.BLOCK, BuiltInRegistries.ENTITY_TYPE, BuiltInRegistries.ITEM));
        for (Registry<?> registry : BuiltInRegistries.REGISTRY) if (!order.contains(registry)) order.add(registry);
        // Forge has no registry for creative tabs before 1.19.3, so ours is not among those of the game.
        if (!order.contains(BuiltInRegistries.CREATIVE_MODE_TAB)) order.add(BuiltInRegistries.CREATIVE_MODE_TAB);
        for (Registry<?> registry : registries.created()) if (!order.contains(registry)) order.add(registry);
        for (Registry<?> registry : order) register(registry);
    }

    public static void setup() {
        ModConfig.loadAll(ModConfig.Type.COMMON);
        if (Services.PLATFORM.isClient()) ModConfig.loadAll(ModConfig.Type.CLIENT);
        Services.PLATFORM.registerPayload(industrialnexus.neo.neoforge.common.extensions.MenuDataPayload.TYPE, industrialnexus.neo.neoforge.common.extensions.MenuDataPayload.CODEC,
                null, (payload, context) -> industrialnexus.neo.neoforge.common.extensions.DataMenuType.receive(payload));
        post(new RegisterPayloadHandlersEvent());
        CapabilityHooks.init();
        Services.PLATFORM.exposeCapabilities();
        post(new FMLCommonSetupEvent());
    }

    public static void register(Registry<?> registry) { post(new RegisterEvent(registry)); }

    /** Sends an event to every bundled mod. */
    public static <T extends Event & IModBusEvent> T post(T event) {
        INTERNAL.post(event);
        for (ModContainer container : ModList.get().containers()) with(container, () -> container.getEventBus().post(event));
        return event;
    }

    private static void with(ModContainer container, Runnable work) {
        ModContainer before = ModLoadingContext.get().active();
        ModLoadingContext.get().setActiveContainer(container);
        try {
            work.run();
        } finally {
            ModLoadingContext.get().setActiveContainer(before);
        }
    }

    private static void construct(ModContainer container) {
        List<AnnotationData> mains = new ArrayList<>(), subscribers = new ArrayList<>();
        for (AnnotationData data : ModList.get().getModFileById(container.getModId()).scan().annotations()) {
            if (data.annotationType().equals(Type.getType(Mod.class)) && container.getModId().equals(data.annotationData().get("value")) && here(data, "dist")) mains.add(data);
            if (data.annotationType().equals(Type.getType(EventBusSubscriber.class)) && here(data, "value")) subscribers.add(data);
        }
        if (mains.isEmpty()) throw new IllegalStateException("The mod " + container.getModId() + " has no main class");
        // Classes for one side only come after the common one.
        mains.sort(Comparator.comparing(d -> d.annotationData().containsKey("dist")));
        for (AnnotationData data : subscribers) subscribe(container, load(data.clazz()));
        for (AnnotationData data : mains) instantiate(container, load(data.clazz()));
    }

    private static boolean here(AnnotationData data, String key) {
        List<String> sides = data.enums(key);
        Dist dist = FMLEnvironment.getDist();
        return sides == null || sides.contains(dist.name());
    }

    private static Class<?> load(Type type) {
        try {
            return Class.forName(type.getClassName(), true, ModLoader.class.getClassLoader());
        } catch (ClassNotFoundException | LinkageError e) {
            throw new IllegalStateException("Could not load " + type.getClassName(), e);
        }
    }

    /** The methods of one class may listen to events of the mod and of the game. */
    private static void subscribe(ModContainer container, Class<?> type) {
        ((SimpleEventBus) container.getEventBus()).register(type, IModBusEvent.class::isAssignableFrom);
        ((SimpleEventBus) NeoForge.EVENT_BUS).register(type, event -> !IModBusEvent.class.isAssignableFrom(event));
    }

    private static void instantiate(ModContainer container, Class<?> type) {
        Map<Class<?>, Object> values = Map.of(IEventBus.class, container.getEventBus(), ModContainer.class, container, Dist.class, FMLEnvironment.getDist());
        Constructor<?> constructor = type.getConstructors()[0];
        try {
            constructor.newInstance(Arrays.stream(constructor.getParameterTypes()).map(values::get).toArray());
        } catch (InvocationTargetException e) {
            throw new IllegalStateException("Cannot make the mod " + container.getModId(), e.getCause());
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot make the mod " + container.getModId(), e);
        }
    }
}
