package industrialnexus.extremereactors;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.material.Fluid;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Locale;

/** Fuels and wastes with the values of the original mod. One ingot is worth 1000 mB. */
public enum Reactant {
    CYANITE(0x5387b7, null, 0, 0, 0, 0, 0, 0),
    MAGENTITE(0xe41de4, null, 0, 0, 0, 0, 0, 0),
    ROSSINITE(0xff0000, null, 0, 0, 0, 0, 0, 0),
    YELLORIUM(0xc6ba54, CYANITE, 1.05f, 1.5f, 0.5f, 1.0f, 0.01f, 0.0007f, "uranium"),
    BLUTONIUM(0x17179c, MAGENTITE, 1.0871f, 2.23f, 0.6f, 2.0f, 0.0137f, 0.0006f, "plutonium"),
    VERDERIUM(0x00ff00, ROSSINITE, 1.0984f, 3.74f, 0.8741f, 2.0049f, 0.0312f, 0.0081f);

    public static final int INGOT = 1000;

    public final String id = name().toLowerCase(Locale.ROOT);
    public final int color;
    /** What this fuel turns into; null for a waste. */
    public final @Nullable Reactant waste;
    public final float reactivity;
    public final float moderation;
    public final float absorption;
    public final float hardnessDivisor;
    public final float fissionEventsPerFuel;
    public final float fuelPerFissionEvent;
    public final TagKey<Fluid> fluid = TagKey.create(Registries.FLUID, c(id));
    private final List<TagKey<Item>> ingots;
    private final List<TagKey<Item>> blocks;

    Reactant(int color, @Nullable Reactant waste, float reactivity, float moderation, float absorption, float hardnessDivisor,
             float fissionEventsPerFuel, float fuelPerFissionEvent, String... aliases) {
        this.color = color;
        this.waste = waste;
        this.reactivity = reactivity;
        this.moderation = moderation;
        this.absorption = absorption;
        this.hardnessDivisor = hardnessDivisor;
        this.fissionEventsPerFuel = fissionEventsPerFuel;
        this.fuelPerFissionEvent = fuelPerFissionEvent;
        String other = aliases.length > 0 ? aliases[0] : id;
        this.ingots = List.of(item("ingots/" + id), item("ingots/" + other));
        this.blocks = List.of(item("storage_blocks/" + id), item("storage_blocks/" + other));
    }

    private static ResourceLocation c(String path) {
        return ResourceLocation.fromNamespaceAndPath("c", path);
    }

    private static TagKey<Item> item(String path) {
        return TagKey.create(Registries.ITEM, c(path));
    }

    public boolean isFuel() {
        return waste != null;
    }

    /** The amount one such item holds of this reactant, 0 when it is something else. */
    public int amountIn(Item item) {
        var holder = item.builtInRegistryHolder();
        return ingots.stream().anyMatch(holder::is) ? INGOT : blocks.stream().anyMatch(holder::is) ? 9 * INGOT : 0;
    }

    public static @Nullable Reactant of(Item item, boolean fuel) {
        for (Reactant reactant : values()) {
            if (reactant.isFuel() == fuel && reactant.amountIn(item) > 0) {
                return reactant;
            }
        }
        return null;
    }

    public static @Nullable Reactant of(Fluid fluid, boolean fuel) {
        for (Reactant reactant : values()) {
            if (reactant.isFuel() == fuel && fluid.builtInRegistryHolder().is(reactant.fluid)) {
                return reactant;
            }
        }
        return null;
    }

    public static @Nullable Reactant byId(String id) {
        for (Reactant reactant : values()) {
            if (reactant.id.equals(id)) {
                return reactant;
            }
        }
        return null;
    }
}
