package industrialnexus.older;

import com.mojang.serialization.Lifecycle;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.BiConsumer;
import java.util.function.Supplier;
import net.minecraft.core.MappedRegistry;
import net.minecraft.core.NonNullList;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/** Creative tabs that say themselves what is in them. In this version the items do that. */
public final class Tabs {
    /** Those who add something to every tab. */
    public static final List<BiConsumer<CreativeModeTab, FabricItemGroupEntries>> MORE = new CopyOnWriteArrayList<>();
    private static final List<Tab> ALL = new CopyOnWriteArrayList<>();
    private static Map<Item, List<ItemStack>> found = Map.of();
    private static long when;

    private Tabs() {}

    static Registry<CreativeModeTab> registry() {
        WritableRegistry<CreativeModeTab> registry = new MappedRegistry<>(Registries.CREATIVE_MODE_TAB, Lifecycle.stable(), null);
        TabIndex.register(registry);
        return registry;
    }

    /** What the search shows of an item, or null if none of our tabs has it. */
    public static synchronized @Nullable List<ItemStack> search(Item item) {
        long now = System.currentTimeMillis();
        if (now - when > 2000) {
            Map<Item, List<ItemStack>> all = new HashMap<>();
            for (Tab tab : ALL) for (ItemStack stack : tab.content().search) all.computeIfAbsent(stack.getItem(), x -> new ArrayList<>()).add(stack);
            found = all;
        }
        when = now;
        return found.get(item);
    }

    static final class Tab extends CreativeModeTab {
        private final Component title;
        private final Supplier<ItemStack> icon;
        private final CreativeModeTab$DisplayItemsGenerator items;

        Tab(Component title, Supplier<ItemStack> icon, CreativeModeTab$DisplayItemsGenerator items) {
            super(TabIndex.next(), "industrialnexus" + ALL.size());
            this.title = title;
            this.icon = icon;
            this.items = items;
            ALL.add(this);
        }

        @Override
        public Component getDisplayName() { return title; }

        @Override
        public ItemStack makeIcon() { return icon.get(); }

        FabricItemGroupEntries content() {
            FabricItemGroupEntries entries = new FabricItemGroupEntries(new CreativeModeTab$ItemDisplayParameters(FeatureFlags.VANILLA_SET, true, Older.registries()));
            items.accept(entries.getContext(), entries);
            for (var more : MORE) more.accept(this, entries);
            return entries;
        }

        @Override
        public void fillItemList(NonNullList<ItemStack> into) { into.addAll(content().display); }
    }
}
