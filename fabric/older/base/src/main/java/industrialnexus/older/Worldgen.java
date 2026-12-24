package industrialnexus.older;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.function.BiFunction;
import net.minecraft.core.Registry;
import net.minecraft.data.BuiltinRegistries;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import org.jetbrains.annotations.Nullable;

/** What only a data pack adds to world generation makes the game warn about experimental settings, so it is registered. */
public final class Worldgen {
    /** Finds a file of the mod that the first one belongs to. */
    public static volatile BiFunction<ResourceLocation, String, @Nullable Path> files;

    private Worldgen() {}

    public static void add(ResourceKey<PlacedFeature> key) {
        if (BuiltinRegistries.PLACED_FEATURE.containsKey(key)) return;
        JsonElement placed = read(key.location(), "placed_feature");
        if (placed == null) return;
        ResourceLocation feature = new ResourceLocation(placed.getAsJsonObject().get("feature").getAsString());
        if (!BuiltinRegistries.CONFIGURED_FEATURE.containsKey(feature)) {
            JsonElement configured = read(feature, "configured_feature");
            if (configured != null) register(BuiltinRegistries.CONFIGURED_FEATURE, feature, ConfiguredFeature.DIRECT_CODEC, configured);
        }
        register(BuiltinRegistries.PLACED_FEATURE, key.location(), PlacedFeature.DIRECT_CODEC, placed);
    }

    private static <T> void register(Registry<T> registry, ResourceLocation id, Codec<T> codec, JsonElement json) {
        BuiltinRegistries.register(registry, id, codec.parse(RegistryOps.create(JsonOps.INSTANCE, BuiltinRegistries.ACCESS), json).getOrThrow(false, problem -> { throw new IllegalStateException(id + ": " + problem); }));
    }

    private static @Nullable JsonElement read(ResourceLocation id, String kind) {
        Path file = files.apply(id, "nexus/" + id.getNamespace() + "/worldgen/" + kind + "/" + id.getPath() + ".json");
        try {
            return file == null ? null : JsonParser.parseString(Files.readString(file));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
