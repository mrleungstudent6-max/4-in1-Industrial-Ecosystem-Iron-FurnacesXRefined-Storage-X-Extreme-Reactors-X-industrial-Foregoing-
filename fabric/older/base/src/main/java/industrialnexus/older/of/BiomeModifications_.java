package industrialnexus.older.of;

import industrialnexus.older.Worldgen;
import java.util.function.Predicate;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectionContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

public final class BiomeModifications_ {
    private BiomeModifications_() {}

    public static void addFeature(Predicate<BiomeSelectionContext> where, GenerationStep.Decoration step, ResourceKey<PlacedFeature> feature) {
        Worldgen.files = (id, path) -> FabricLoader.getInstance().getModContainer(id.getNamespace()).flatMap(mod -> mod.findPath(path)).orElse(null);
        Worldgen.add(feature);
        BiomeModifications.addFeature(where, step, feature);
    }
}
