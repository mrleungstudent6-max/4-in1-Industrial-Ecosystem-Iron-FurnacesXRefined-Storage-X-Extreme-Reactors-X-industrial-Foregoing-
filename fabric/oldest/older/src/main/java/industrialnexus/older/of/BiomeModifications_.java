package industrialnexus.older.of;

import industrialnexus.older.Worldgen;
import java.util.Optional;
import java.util.function.Predicate;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectionContext;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.ConfiguredStructureFeature;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

public final class BiomeModifications_ {
    private BiomeModifications_() {}

    public static void addFeature(Predicate<BiomeSelectionContext> where, GenerationStep.Decoration step, ResourceKey<PlacedFeature> feature) {
        Worldgen.files = (id, path) -> FabricLoader.getInstance().getModContainer(id.getNamespace()).flatMap(mod -> mod.findPath(path)).orElse(null);
        Worldgen.add(feature);
        BiomeModifications.addFeature(context -> where.test(new Dimensions(context)), step, feature);
    }

    /** 1.18.2 has no biome tags for the overworld and the end, so those ask for the dimension. */
    private record Dimensions(BiomeSelectionContext biome) implements BiomeSelectionContext {
        @Override
        public boolean hasTag(TagKey<Biome> tag) {
            return switch (tag.location().toString()) {
                case "minecraft:is_overworld" -> biome.canGenerateIn(LevelStem.OVERWORLD);
                case "minecraft:is_nether" -> biome.canGenerateIn(LevelStem.NETHER);
                case "minecraft:is_end" -> biome.canGenerateIn(LevelStem.END);
                default -> biome.hasTag(tag);
            };
        }

        @Override
        public ResourceKey<Biome> getBiomeKey() { return biome.getBiomeKey(); }

        @Override
        public Biome getBiome() { return biome.getBiome(); }

        @Override
        public Holder<Biome> getBiomeRegistryEntry() { return biome.getBiomeRegistryEntry(); }

        @Override
        public Optional<ResourceKey<ConfiguredFeature<?, ?>>> getFeatureKey(ConfiguredFeature<?, ?> feature) { return biome.getFeatureKey(feature); }

        @Override
        public Optional<ResourceKey<PlacedFeature>> getPlacedFeatureKey(PlacedFeature feature) { return biome.getPlacedFeatureKey(feature); }

        @Override
        public boolean validForStructure(ResourceKey<ConfiguredStructureFeature<?, ?>> structure) { return biome.validForStructure(structure); }

        @Override
        public Optional<ResourceKey<ConfiguredStructureFeature<?, ?>>> getStructureKey(ConfiguredStructureFeature<?, ?> structure) { return biome.getStructureKey(structure); }

        @Override
        public boolean canGenerateIn(ResourceKey<LevelStem> dimension) { return biome.canGenerateIn(dimension); }
    }
}
