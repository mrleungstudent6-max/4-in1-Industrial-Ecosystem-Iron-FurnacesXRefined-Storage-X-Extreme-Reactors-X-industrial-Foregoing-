package industrialnexus.back;

import com.mojang.authlib.GameProfile;
import com.mojang.serialization.Codec;
import java.util.function.BiConsumer;
import java.util.function.Function;
import net.minecraft.core.Registry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.food.FoodProperties;
import org.jetbrains.annotations.Nullable;

/** What this version of the game keeps in the NBT of a stack in its own way. */
public final class DataComponents {
    public static final DataComponentType<CustomData> CUSTOM_DATA = register("custom_data", DataComponentType.<CustomData>builder().persistent(CustomData.CODEC).build());
    public static final DataComponentType<CustomData> BLOCK_ENTITY_DATA = vanilla("block_entity_data", CustomData.CODEC,
            root -> root.get("BlockEntityTag") instanceof CompoundTag tag ? CustomData.view(tag) : null, (root, value) -> put(root, "BlockEntityTag", value == null || value.isEmpty() ? null : value.copyTag()));
    public static final DataComponentType<Component> CUSTOM_NAME = vanilla("custom_name", ComponentSerialization.CODEC, root -> {
        if (!(root.get("display") instanceof CompoundTag display) || !display.contains("Name", Tag.TAG_STRING)) return null;
        try {
            return Component.Serializer.fromJson(display.getString("Name"));
        } catch (RuntimeException e) { return null; }
    }, (root, value) -> {
        CompoundTag display = root.getCompound("display");
        put(display, "Name", value == null ? null : net.minecraft.nbt.StringTag.valueOf(Component.Serializer.toJson(value)));
        put(root, "display", display.isEmpty() ? null : display);
    });
    public static final DataComponentType<ItemEnchantments> ENCHANTMENTS = enchantments("enchantments", "Enchantments");
    public static final DataComponentType<ItemEnchantments> STORED_ENCHANTMENTS = enchantments("stored_enchantments", "StoredEnchantments");
    public static final DataComponentType<Integer> REPAIR_COST = vanilla("repair_cost", Codec.INT, root -> root.contains("RepairCost", Tag.TAG_ANY_NUMERIC) ? (Integer) root.getInt("RepairCost") : null,
            (root, value) -> put(root, "RepairCost", value == null || value == 0 ? null : net.minecraft.nbt.IntTag.valueOf(value)));
    public static final DataComponentType<Unbreakable> UNBREAKABLE = vanilla("unbreakable", Codec.unit(new Unbreakable(true)), root -> root.getBoolean("Unbreakable") ? new Unbreakable(true) : null,
            (root, value) -> put(root, "Unbreakable", value == null ? null : net.minecraft.nbt.ByteTag.ONE));
    public static final DataComponentType<Fireworks> FIREWORKS = vanilla("fireworks", null, root -> root.get("Fireworks") instanceof CompoundTag tag ? Fireworks.read(tag) : null,
            (root, value) -> put(root, "Fireworks", value == null ? null : value.write()));
    public static final DataComponentType<PotionContents> POTION_CONTENTS = vanilla("potion_contents", null, PotionContents::read, PotionContents::write);
    public static final DataComponentType<ResolvableProfile> PROFILE = vanilla("profile", null, root -> {
        GameProfile profile = root.get("SkullOwner") instanceof CompoundTag tag ? NbtUtils.readGameProfile(tag) : null;
        return profile == null ? null : new ResolvableProfile(profile);
    }, (root, value) -> put(root, "SkullOwner", value == null ? null : NbtUtils.writeGameProfile(new CompoundTag(), value.gameProfile())));
    /** Belongs to the item and is asked for there. */
    public static final DataComponentType<FoodProperties> FOOD = vanilla("food", null, root -> null, (root, value) -> {});

    private DataComponents() {}

    static void init() {}

    static void put(CompoundTag root, String name, @Nullable Tag value) {
        if (value == null) root.remove(name);
        else root.put(name, value);
    }

    private static <T> DataComponentType<T> register(String name, DataComponentType<T> type) { return Registry.register(Components.REGISTRY, new ResourceLocation(name), type); }

    private static <T> DataComponentType<T> vanilla(String name, @Nullable Codec<T> codec, Function<CompoundTag, @Nullable T> read, BiConsumer<CompoundTag, @Nullable T> write) { return register(name, DataComponentType.vanilla(codec, read, write)); }

    private static DataComponentType<ItemEnchantments> enchantments(String name, String key) {
        return vanilla(name, ItemEnchantments.CODEC, root -> root.get(key) instanceof ListTag list ? ItemEnchantments.read(list) : null,
                (root, value) -> put(root, key, value == null || value.isEmpty() ? null : value.write()));
    }
}
