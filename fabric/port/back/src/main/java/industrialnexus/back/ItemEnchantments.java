package industrialnexus.back;

import com.mojang.serialization.Codec;
import it.unimi.dsi.fastutil.objects.Object2IntLinkedOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntMaps;
import java.util.Collections;
import java.util.Set;
import java.util.function.Predicate;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.enchantment.Enchantment;

public final class ItemEnchantments {
    public static final ItemEnchantments EMPTY = new ItemEnchantments(new Object2IntLinkedOpenHashMap<>());
    private static final Codec<ItemEnchantments> LEVELS = Codec.unboundedMap(BuiltInRegistries.ENCHANTMENT.holderByNameCodec(), Codec.INT).xmap(map -> new ItemEnchantments(new Object2IntLinkedOpenHashMap<>(map)), e -> e.levels);
    public static final Codec<ItemEnchantments> CODEC = Codec.either(LEVELS, LEVELS.fieldOf("levels").codec()).xmap(e -> e.map(a -> a, b -> b), com.mojang.datafixers.util.Either::left);
    private final Object2IntLinkedOpenHashMap<Holder<Enchantment>> levels;

    private ItemEnchantments(Object2IntLinkedOpenHashMap<Holder<Enchantment>> levels) { this.levels = levels; }

    static ItemEnchantments read(ListTag list) {
        var levels = new Object2IntLinkedOpenHashMap<Holder<Enchantment>>();
        for (int i = 0; i < list.size(); i++) {
            CompoundTag tag = list.getCompound(i);
            ResourceLocation id = ResourceLocation.tryParse(tag.getString("id"));
            Enchantment enchantment = id == null ? null : BuiltInRegistries.ENCHANTMENT.get(id);
            if (enchantment != null) levels.put(BuiltInRegistries.ENCHANTMENT.wrapAsHolder(enchantment), tag.getInt("lvl"));
        }
        return new ItemEnchantments(levels);
    }

    ListTag write() {
        ListTag list = new ListTag();
        levels.object2IntEntrySet().forEach(e -> {
            CompoundTag tag = new CompoundTag();
            tag.putString("id", String.valueOf(BuiltInRegistries.ENCHANTMENT.getKey(e.getKey().value())));
            tag.putShort("lvl", (short) e.getIntValue());
            list.add(tag);
        });
        return list;
    }

    public int getLevel(Holder<Enchantment> enchantment) { return levels.getInt(enchantment); }

    public Set<Holder<Enchantment>> keySet() { return Collections.unmodifiableSet(levels.keySet()); }

    public Set<Object2IntMap.Entry<Holder<Enchantment>>> entrySet() { return Object2IntMaps.unmodifiable(levels).object2IntEntrySet(); }

    public int size() { return levels.size(); }

    public boolean isEmpty() { return levels.isEmpty(); }

    @Override
    public boolean equals(Object o) { return o instanceof ItemEnchantments e && e.levels.equals(levels); }

    @Override
    public int hashCode() { return levels.hashCode(); }

    public static final class Mutable {
        private final Object2IntLinkedOpenHashMap<Holder<Enchantment>> levels;

        public Mutable(ItemEnchantments from) { levels = new Object2IntLinkedOpenHashMap<>(from.levels); }

        public int getLevel(Holder<Enchantment> enchantment) { return levels.getInt(enchantment); }

        public Set<Holder<Enchantment>> keySet() { return levels.keySet(); }

        public void removeIf(Predicate<Holder<Enchantment>> filter) { levels.keySet().removeIf(filter); }

        public void set(Holder<Enchantment> enchantment, int level) {
            if (level <= 0) levels.removeInt(enchantment);
            else levels.put(enchantment, Math.min(level, 255));
        }

        public ItemEnchantments toImmutable() { return new ItemEnchantments(new Object2IntLinkedOpenHashMap<>(levels)); }
    }
}
