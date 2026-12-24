package industrialnexus.older;

import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.data.BuiltinRegistries;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.core.Holder;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.world.BiomeLoadingEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.event.lifecycle.InterModEnqueueEvent;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.loading.LoadingModList;
import net.minecraftforge.server.ServerLifecycleHooks;
import org.jetbrains.annotations.Nullable;

/** Started by the compatibility layer. */
public final class OlderMain {
    private static final List<Added> FEATURES = new ArrayList<>();

    private OlderMain() {}

    public static void init(IEventBus bus) {
        Older.registries = OlderMain::registries;
        Tabs.MORE.add((tab, entries) -> BuiltInRegistries.CREATIVE_MODE_TAB.getResourceKey(tab).ifPresent(key -> bus.post(new BuildCreativeModeTabContentsEvent(key, entries))));
        Worldgen.files = OlderMain::file;
        bus.addListener(EventPriority.NORMAL, false, FMLCommonSetupEvent.class, event -> event.enqueueWork(OlderMain::features));
        MinecraftForge.EVENT_BUS.addListener(EventPriority.HIGH, false, BiomeLoadingEvent.class, OlderMain::biome);
        var mods = LoadingModList.get();
        if (mods.getModFileById("curios") != null && mods.getModFileById("industrialforegoing") != null)
            bus.addListener(EventPriority.NORMAL, false, InterModEnqueueEvent.class, event -> CuriosSlots.ask(event));
    }

    static @Nullable RegistryAccess registries() {
        var running = ServerLifecycleHooks.getCurrentServer();
        return running == null ? null : running.registryAccess();
    }

    private static @Nullable Path file(ResourceLocation mod, String path) {
        var file = LoadingModList.get().getModFileById(mod.getNamespace());
        Path found = file == null ? null : file.getFile().findResource(path.split("/"));
        return found != null && Files.exists(found) ? found : null;
    }

    /** Registered here, because the game warns about experimental settings when a data pack adds them. A data pack can still replace them. */
    private static void features() {
        for (String mod : Sprites.OURS) {
            Path folder = file(new ResourceLocation(mod, "x"), "nexus/" + mod + "/biome_modifier");
            if (folder == null) continue;
            try (var files = Files.list(folder)) {
                for (Path file : (Iterable<Path>) files.sorted()::iterator) {
                    JsonObject json = JsonParser.parseString(Files.readString(file)).getAsJsonObject();
                    var feature = ResourceKey.create(Registry.PLACED_FEATURE_REGISTRY, new ResourceLocation(json.get("features").getAsString()));
                    Worldgen.add(feature);
                    FEATURES.add(new Added(BuiltinRegistries.PLACED_FEATURE.getHolderOrThrow(feature), GenerationStep.Decoration.valueOf(json.get("step").getAsString().toUpperCase(Locale.ROOT)), json.get("biomes").getAsString()));
                }
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        }
    }

    /** Biomes are loaded before their tags are known. */
    private static void biome(BiomeLoadingEvent event) {
        if (event.getName() == null) return;
        var types = BiomeDictionary.getTypes(ResourceKey.create(Registry.BIOME_REGISTRY, event.getName()));
        String is = switch (event.getCategory()) {
            case NETHER -> "nether";
            case THEEND -> "end";
            case NONE -> null;
            default -> "overworld";
        };
        if (types.contains(BiomeDictionary.Type.NETHER)) is = "nether";
        else if (types.contains(BiomeDictionary.Type.END)) is = "end";
        for (Added added : FEATURES) if (is != null && added.where.endsWith("is_" + is)) event.getGeneration().addFeature(added.step, added.feature);
    }

    private record Added(Holder<PlacedFeature> feature, GenerationStep.Decoration step, String where) {}
}
