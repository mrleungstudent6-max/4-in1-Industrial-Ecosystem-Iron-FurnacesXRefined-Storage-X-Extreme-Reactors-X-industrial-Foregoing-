package industrialnexus.extremereactors;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/** What the blocks inside reactors and turbines do. The values are those of Extreme Reactors 2 (MIT). */
public final class GameData {
    /**
     * @param absorption     share of the radiation it takes in
     * @param heatEfficiency share of that radiation that becomes heat
     * @param moderation     how much it slows the radiation down
     * @param conductivity   how well it moves heat
     */
    public record Moderator(float absorption, float heatEfficiency, float moderation, float conductivity) {
    }

    public record Coil(float efficiency, float bonus, float extraction) {
    }

    public static final Moderator AIR = new Moderator(0.1f, 0.25f, 1.1f, 0.05f);

    public static final Map<TagKey<Block>, Moderator> SOLID_MODERATORS = new LinkedHashMap<>();
    public static final Map<ResourceLocation, Moderator> FLUID_MODERATORS = new LinkedHashMap<>();
    public static final Map<TagKey<Block>, Coil> COILS = new LinkedHashMap<>();

    /** Lookups by block; emptied whenever tags are loaded. */
    private static Map<Block, Object> moderatorCache = new IdentityHashMap<>();
    private static final Object NOTHING = new Object();

    static {
        tag("c:storage_blocks/apatite", 0.48f, 0.73f, 1.30f, 0.15f);
        tag("c:storage_blocks/cinnabar", 0.48f, 0.75f, 1.32f, 0.15f);
        tag("c:storage_blocks/iron", 0.50f, 0.75f, 1.40f, 0.6f);
        tag("c:storage_blocks/manasteel", 0.60f, 0.75f, 1.50f, 0.6f);
        tag("c:storage_blocks/elementium", 0.61f, 0.77f, 1.52f, 2.5f);
        tag("c:storage_blocks/nickel", 0.51f, 0.77f, 1.40f, 0.6f);
        tag("c:storage_blocks/gold", 0.52f, 0.80f, 1.45f, 2.0f);
        tag("c:storage_blocks/diamond", 0.55f, 0.85f, 1.50f, 3.0f);
        tag("c:storage_blocks/netherite", 0.55f, 0.95f, 1.65f, 3.0f);
        tag("c:storage_blocks/terrasteel", 0.57f, 0.87f, 1.52f, 3.0f);
        tag("c:storage_blocks/emerald", 0.55f, 0.85f, 1.50f, 2.5f);
        tag("c:glass_blocks/colorless", 0.20f, 0.25f, 1.10f, 0.3f);
        tag("c:storage_blocks/copper", 0.50f, 0.75f, 1.40f, 1.0f);
        tag("c:storage_blocks/brass", 0.52f, 0.78f, 1.42f, 1.0f);
        tag("c:storage_blocks/osmium", 0.51f, 0.77f, 1.41f, 1.0f);
        tag("c:storage_blocks/refined_obsidian", 0.53f, 0.79f, 1.42f, 1.0f);
        tag("c:storage_blocks/refined_glowstone", 0.54f, 0.79f, 1.44f, 2.5f);
        tag("c:storage_blocks/bronze", 0.51f, 0.77f, 1.41f, 1.0f);
        tag("c:storage_blocks/zinc", 0.51f, 0.77f, 1.41f, 1.0f);
        tag("c:storage_blocks/aluminum", 0.50f, 0.78f, 1.42f, 0.6f);
        tag("c:storage_blocks/steel", 0.50f, 0.78f, 1.42f, 0.6f);
        tag("c:storage_blocks/invar", 0.50f, 0.79f, 1.43f, 0.6f);
        tag("c:storage_blocks/tin", 0.50f, 0.73f, 1.38f, 1.5f);
        tag("c:storage_blocks/silver", 0.51f, 0.79f, 1.43f, 1.5f);
        tag("c:storage_blocks/signalum", 0.51f, 0.75f, 1.42f, 1.0f);
        tag("c:storage_blocks/lumium", 0.51f, 0.79f, 1.45f, 1.5f);
        tag("c:storage_blocks/lead", 0.75f, 0.75f, 1.75f, 1.5f);
        tag("c:storage_blocks/electrum", 0.53f, 0.82f, 1.47f, 2.2f);
        tag("c:storage_blocks/platinum", 0.57f, 0.86f, 1.58f, 2.5f);
        tag("c:storage_blocks/enderium", 0.60f, 0.88f, 1.60f, 3.0f);
        tag("c:storage_blocks/draconium", 0.59f, 0.88f, 1.60f, 3.3f);
        tag("c:storage_blocks/draconium_awakened", 0.76f, 0.88f, 1.78f, 4.8f);
        tag("c:storage_blocks/graphite", 0.10f, 0.50f, 2.00f, 2.0f);
        tag("c:storage_blocks/dragonsteel", 0.55f, 0.81f, 1.46f, 1.5f);
        tag("c:storage_blocks/twinite", 0.50f, 0.78f, 1.42f, 1.0f);
        tag("c:storage_blocks/shellite", 0.52f, 0.78f, 1.42f, 2.0f);
        tag("c:storage_blocks/allthemodium", 0.697f, 0.942f, 3.84f, 3.65f);
        tag("c:storage_blocks/vibranium", 0.24f, 0.81f, 7.47f, 4.38f);
        tag("c:storage_blocks/unobtainium", 0.972f, 0.91f, 3.074f, 5.0f);
        tag("minecraft:ice", 0.33f, 0.33f, 1.15f, 0.1f);
        tag("bigreactors:dry_ice", 0.42f, 0.52f, 1.32f, 0.1f);

        fluid("bigreactors:cryomisi", 0.75f, 0.55f, 1.60f, 2.5f);
        fluid("bigreactors:cryomisi_flowing", 0.68f, 0.49f, 1.40f, 2.5f);
        fluid("bigreactors:tangerium", 0.90f, 0.75f, 2.00f, 2.0f);
        fluid("bigreactors:tangerium_flowing", 0.84f, 0.69f, 1.70f, 2.0f);
        fluid("bigreactors:redfrigium", 0.66f, 0.95f, 6.00f, 3.0f);
        fluid("bigreactors:redfrigium_flowing", 0.57f, 0.86f, 5.00f, 3.0f);
        fluid("minecraft:water", 0.33f, 0.5f, 1.33f, 0.1f);
        fluid("minecraft:flowing_water", 0.33f, 0.5f, 1.33f, 0.1f);
        fluid("astralsorcery:liquid_starlight", 0.92f, 0.80f, 2.00f, 3.0f);
        fluid("astralsorcery:liquid_starlight_flowing", 0.80f, 0.85f, 2.00f, 3.0f);
        fluid("bloodmagic:life_essence_fluid", 0.80f, 0.55f, 1.75f, 2.5f);
        fluid("bloodmagic:life_essence_fluid_flowing", 0.70f, 0.55f, 1.75f, 2.5f);
        fluid("mekanism:hydrofluoric_acid", 0.68f, 0.45f, 1.40f, 2.5f);
        fluid("mekanism:flowing_hydrofluoric_acid", 0.60f, 0.45f, 1.40f, 2.5f);
        fluid("mekanism:sodium", 0.28f, 0.60f, 1.70f, 1.0f);
        fluid("mekanism:flowing_sodium", 0.23f, 0.60f, 1.70f, 1.0f);
        fluid("mekanism:hydrogen_chloride", 0.38f, 0.65f, 1.70f, 1.0f);
        fluid("mekanism:flowing_hydrogen_chloride", 0.31f, 0.65f, 1.70f, 1.0f);
        fluid("mekanism:ethene", 0.45f, 0.65f, 1.90f, 1.5f);
        fluid("mekanism:flowing_ethene", 0.37f, 0.65f, 1.90f, 1.5f);
        fluid("thermal:ender", 0.92f, 0.76f, 2.02f, 2.0f);
        fluid("thermal:ender_flowing", 0.90f, 0.75f, 2.00f, 2.0f);
        fluid("thermal:redstone", 0.77f, 0.56f, 1.61f, 2.5f);
        fluid("thermal:redstone_flowing", 0.75f, 0.55f, 1.60f, 2.5f);
        fluid("allthemodium:molten_allthemodium", 0.697f, 0.942f, 3.84f, 3.65f);
        fluid("allthemodium:molten_vibranium", 0.24f, 0.81f, 7.47f, 4.38f);
        fluid("allthemodium:molten_unobtainium", 0.972f, 0.91f, 3.074f, 5.0f);

        coil("c:storage_blocks/iron", 1.0f, 1.0f, 1.0f);
        coil("c:storage_blocks/manasteel", 1.2f, 1.03f, 1.23f);
        coil("c:storage_blocks/elementium", 1.3f, 1.05f, 1.23f);
        coil("c:storage_blocks/nickel", 1.15f, 1.06f, 1.0f);
        coil("c:storage_blocks/gold", 2.0f, 1.0f, 1.75f);
        coil("c:storage_blocks/netherite", 2.2f, 1.02f, 1.8f);
        coil("c:storage_blocks/terrasteel", 2.1f, 1.01f, 1.75f);
        coil("c:storage_blocks/copper", 1.2f, 1.0f, 1.2f);
        coil("c:storage_blocks/tin", 1.1f, 1.0f, 1.1f);
        coil("c:storage_blocks/osmium", 1.2f, 1.0f, 1.2f);
        coil("c:storage_blocks/refined_obsidian", 1.2f, 1.03f, 1.28f);
        coil("c:storage_blocks/refined_glowstone", 1.25f, 1.05f, 1.28f);
        coil("c:storage_blocks/cobalt", 1.2f, 1.0f, 1.2f);
        coil("c:storage_blocks/zinc", 1.35f, 1.0f, 1.3f);
        coil("c:storage_blocks/ardite", 1.35f, 1.0f, 1.3f);
        coil("c:storage_blocks/lead", 1.35f, 1.01f, 1.3f);
        coil("c:storage_blocks/brass", 1.4f, 1f, 1.2f);
        coil("c:storage_blocks/bronze", 1.4f, 1.0f, 1.2f);
        coil("c:storage_blocks/aluminum", 1.5f, 1.0f, 1.3f);
        coil("c:storage_blocks/steel", 1.5f, 1.0f, 1.3f);
        coil("c:storage_blocks/invar", 1.5f, 1.0f, 1.4f);
        coil("c:storage_blocks/silver", 1.7f, 1.0f, 1.5f);
        coil("c:storage_blocks/signalum", 1.6f, 1.0f, 1.4f);
        coil("c:storage_blocks/lumium", 1.7f, 1.02f, 1.7f);
        coil("c:storage_blocks/electrum", 2.5f, 1.0f, 2.0f);
        coil("c:storage_blocks/platinum", 3.0f, 1.0f, 2.5f);
        coil("c:storage_blocks/manyullyn", 3.5f, 1f, 2.5f);
        coil("c:storage_blocks/enderium", 3.0f, 1.02f, 3.0f);
        coil("c:storage_blocks/ludicrite", 5.23f, 1.03939f, 3.45f);
        coil("c:storage_blocks/ridiculite", 7.47f, 1.2055f, 3.46f);
        coil("c:storage_blocks/inanite", 9.76f, 1.3f, 6.9328f);
        coil("c:storage_blocks/insanite", 13.74f, 1.41f, 6.9328f);
    }

    private GameData() {
    }

    private static TagKey<Block> key(String tag) {
        return TagKey.create(Registries.BLOCK, ResourceLocation.parse(tag));
    }

    private static void tag(String tag, float absorption, float heatEfficiency, float moderation, float conductivity) {
        SOLID_MODERATORS.put(key(tag), new Moderator(absorption, heatEfficiency, moderation, conductivity));
    }

    private static void fluid(String id, float absorption, float heatEfficiency, float moderation, float conductivity) {
        FLUID_MODERATORS.put(ResourceLocation.parse(id), new Moderator(absorption, heatEfficiency, moderation, conductivity));
    }

    private static void coil(String tag, float efficiency, float bonus, float extraction) {
        COILS.put(key(tag), new Coil(efficiency, bonus, extraction));
    }

    public static synchronized void tagsChanged() {
        moderatorCache = new IdentityHashMap<>();
    }

    /** Null when the block may not be used inside a reactor. */
    public static @Nullable Moderator moderator(BlockState state) {
        if (state.isAir()) {
            return AIR;
        }
        if (!state.getFluidState().isEmpty()) {
            // Still and flowing versions of a fluid differ, and share one block.
            return state.getBlock() instanceof net.minecraft.world.level.block.LiquidBlock
                    ? FLUID_MODERATORS.get(BuiltInRegistries.FLUID.getKey(state.getFluidState().getType())) : null;
        }
        Object found;
        synchronized (GameData.class) {
            found = moderatorCache.computeIfAbsent(state.getBlock(), block -> {
                for (var entry : SOLID_MODERATORS.entrySet()) {
                    if (state.is(entry.getKey())) {
                        return entry.getValue();
                    }
                }
                return NOTHING;
            });
        }
        return found == NOTHING ? null : (Moderator) found;
    }

    /** Null when the block is no coil material. */
    public static @Nullable Coil coil(BlockState state) {
        for (var entry : COILS.entrySet()) {
            if (state.is(entry.getKey())) {
                return entry.getValue();
            }
        }
        return null;
    }
}
