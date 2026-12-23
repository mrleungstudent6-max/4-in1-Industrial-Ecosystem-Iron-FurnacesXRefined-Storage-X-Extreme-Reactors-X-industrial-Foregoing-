package industrialnexus.back;

import java.util.IdentityHashMap;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.PotionItem;
import org.jetbrains.annotations.Nullable;

/** What every stack of an item has without saying so. */
@SuppressWarnings({"unchecked", "rawtypes"})
public final class DefaultComponents {
    private static final Map<Item.Properties, Map<DataComponentType<?>, Object>> WANTED = new WeakHashMap<>();
    private static final Map<Item, Map<DataComponentType<?>, Object>> ITEMS = new ConcurrentHashMap<>();

    private DefaultComponents() {}

    public static synchronized void want(Item.Properties properties, DataComponentType<?> type, Object value) { WANTED.computeIfAbsent(properties, p -> new IdentityHashMap<>()).put(type, value); }

    /** An item is made. */
    public static synchronized void make(Item item, Item.Properties properties) {
        var wanted = WANTED.get(properties);
        if (wanted != null) ITEMS.put(item, new IdentityHashMap<>(wanted));
    }

    public static @Nullable Object of(Item item, DataComponentType<?> type) {
        var known = ITEMS.get(item);
        Object own = known == null ? null : known.get(type);
        return own == null ? usual(item, type) : own;
    }

    /** What the items of the game have. */
    private static @Nullable Object usual(Item item, DataComponentType<?> type) {
        if (type == DataComponents.REPAIR_COST) return 0;
        if (type == DataComponents.ENCHANTMENTS || type == DataComponents.STORED_ENCHANTMENTS && item == Items.ENCHANTED_BOOK) return ItemEnchantments.EMPTY;
        if (type == DataComponents.FIREWORKS && item == Items.FIREWORK_ROCKET) return new Fireworks(1, java.util.List.of());
        if (type == DataComponents.FOOD) return item.getFoodProperties();
        if (type == DataComponents.POTION_CONTENTS && (item instanceof PotionItem || item == Items.TIPPED_ARROW)) return PotionContents.EMPTY;
        return null;
    }

    public static @Nullable Object read(@Nullable CompoundTag root, DataComponentType type) { return type.read(root); }

    public static boolean isRemoved(@Nullable CompoundTag root, DataComponentType type) { return type.isRemoved(root); }

    public static void write(CompoundTag root, DataComponentType type, @Nullable Object value, boolean mark) { type.write(root, value, mark); }
}
