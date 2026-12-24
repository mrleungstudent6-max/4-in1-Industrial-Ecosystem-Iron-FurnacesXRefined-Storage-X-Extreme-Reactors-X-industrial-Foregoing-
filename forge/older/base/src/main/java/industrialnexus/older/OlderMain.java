package industrialnexus.older;

import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.tags.TagKey;
import net.minecraft.data.BuiltinRegistries;
import net.minecraft.core.HolderSet;
import java.util.Locale;
import net.minecraftforge.common.world.ForgeBiomeModifiers;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegisterEvent;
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
    private OlderMain() {}

    public static void init(IEventBus bus) {
        Older.registries = OlderMain::registries;
        Tabs.MORE.add((tab, entries) -> BuiltInRegistries.CREATIVE_MODE_TAB.getResourceKey(tab).ifPresent(key -> bus.post(new BuildCreativeModeTabContentsEvent(key, entries))));
        Worldgen.files = OlderMain::file;
        bus.addListener(EventPriority.NORMAL, false, RegisterEvent.class, OlderMain::features);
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
    private static void features(RegisterEvent event) {
        if (!event.getRegistryKey().equals(ForgeRegistries.Keys.BIOME_MODIFIERS)) return;
        for (String mod : Sprites.OURS) {
            Path folder = file(new ResourceLocation(mod, "x"), "nexus/" + mod + "/biome_modifier");
            if (folder == null) continue;
            try (var files = Files.list(folder)) {
                for (Path file : (Iterable<Path>) files.sorted()::iterator) {
                    JsonObject json = JsonParser.parseString(Files.readString(file)).getAsJsonObject();
                    var feature = ResourceKey.create(Registry.PLACED_FEATURE_REGISTRY, new ResourceLocation(json.get("features").getAsString()));
                    Worldgen.add(feature);
                    var biomes = BuiltinRegistries.BIOME.getOrCreateTag(TagKey.create(Registry.BIOME_REGISTRY, new ResourceLocation(json.get("biomes").getAsString().substring(1))));
                    var step = GenerationStep.Decoration.valueOf(json.get("step").getAsString().toUpperCase(Locale.ROOT));
                    event.register(ForgeRegistries.Keys.BIOME_MODIFIERS, new ResourceLocation(mod, file.getFileName().toString().replace(".json", "")),
                            () -> new ForgeBiomeModifiers.AddFeaturesBiomeModifier(biomes, HolderSet.direct(BuiltinRegistries.PLACED_FEATURE.getHolderOrThrow(feature)), step));
                }
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        }
    }
}
