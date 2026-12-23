package industrialnexus.back.of;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import industrialnexus.back.Back;
import industrialnexus.back.ByteBufCodecs;
import industrialnexus.back.Components;
import industrialnexus.back.DataComponentPatch;
import industrialnexus.back.DataComponentType;
import industrialnexus.back.DataComponents;
import industrialnexus.back.DefaultComponents;
import industrialnexus.back.Item$TooltipContext;
import industrialnexus.back.StreamCodec;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.enchantment.Enchantment;
import org.jetbrains.annotations.Nullable;

@SuppressWarnings({"unchecked", "rawtypes", "OptionalUsedAsFieldOrParameterType"})
public final class ItemStack_ {
    public static final Codec<Holder<Item>> ITEM_NON_AIR_CODEC = net.minecraft.util.ExtraCodecs.validate(BuiltInRegistries.ITEM.holderByNameCodec(),
            item -> item.value() == Items.AIR ? com.mojang.serialization.DataResult.error(() -> "Item must not be air") : com.mojang.serialization.DataResult.success(item));
    /** Reads what newer versions write into the files of data packs, and writes the NBT as it is here. */
    public static final Codec<ItemStack> CODEC = codec(true);
    public static final Codec<ItemStack> SINGLE_ITEM_CODEC = codec(false);
    public static final Codec<ItemStack> OPTIONAL_CODEC = ExtraCodecs_.emptyMap(CODEC).xmap(o -> o.orElse(ItemStack.EMPTY), stack -> stack.isEmpty() ? Optional.empty() : Optional.of(stack));
    public static final StreamCodec<Object, ItemStack> OPTIONAL_STREAM_CODEC = ByteBufCodecs.simple((buf, stack) -> {
        buf.writeVarInt(stack.isEmpty() ? 0 : stack.getCount());
        if (stack.isEmpty()) return;
        buf.writeId(BuiltInRegistries.ITEM, stack.getItem());
        buf.writeNbt(stack.getTag());
    }, buf -> {
        int count = buf.readVarInt();
        return count <= 0 ? ItemStack.EMPTY : make(buf.readById(BuiltInRegistries.ITEM), count, buf.readNbt());
    });
    public static final StreamCodec<Object, ItemStack> STREAM_CODEC = OPTIONAL_STREAM_CODEC;

    private ItemStack_() {}

    private static Codec<ItemStack> codec(boolean count) {
        return RecordCodecBuilder.create(in -> in.group(
                ITEM_NON_AIR_CODEC.fieldOf("id").forGetter(ItemStack::getItemHolder),
                Codec.INT.optionalFieldOf("count", 1).forGetter(stack -> count ? stack.getCount() : 1),
                Codec.BYTE.optionalFieldOf("Count").forGetter(stack -> Optional.empty()),
                CompoundTag.CODEC.optionalFieldOf("tag").forGetter(stack -> Optional.ofNullable(stack.getTag()).filter(t -> !t.isEmpty())),
                Components.VALUES.optionalFieldOf("components").forGetter(stack -> Optional.empty())
        ).apply(in, (item, n, old, tag, components) -> {
            ItemStack stack = make(item.value(), old.map(Byte::intValue).orElse(n), tag.orElse(null));
            components.ifPresent(all -> all.forEach((type, value) -> set(stack, (DataComponentType) type, value)));
            return stack;
        }));
    }

    private static ItemStack make(@Nullable Item item, int count, @Nullable CompoundTag tag) {
        if (item == null) return ItemStack.EMPTY;
        ItemStack stack = new ItemStack(item, count);
        if (tag != null) stack.setTag(DataComponentPatch.of(tag).copyTag(item));
        return stack;
    }

    public static ItemStack make(Holder item, int count, DataComponentPatch patch) {
        ItemStack stack = new ItemStack((Item) item.value(), count);
        if (!patch.isEmpty()) stack.setTag(patch.copyTag(stack.getItem()));
        return stack;
    }

    // ---------------------------------------------------------------- components

    public static @Nullable Object get(ItemStack stack, DataComponentType type) {
        if (stack.isEmpty()) return null;
        if (type == DataComponents.FOOD) return stack.getItem().getFoodProperties();
        Object value = DefaultComponents.read(stack.getTag(), type);
        return value != null || DefaultComponents.isRemoved(stack.getTag(), type) ? value : DefaultComponents.of(stack.getItem(), type);
    }

    public static Object getOrDefault(ItemStack stack, DataComponentType type, Object other) {
        Object value = get(stack, type);
        return value == null ? other : value;
    }

    public static boolean has(ItemStack stack, DataComponentType type) { return get(stack, type) != null; }

    public static @Nullable Object set(ItemStack stack, DataComponentType type, @Nullable Object value) {
        if (stack.isEmpty()) return null;
        Object before = get(stack, type);
        Object usual = DefaultComponents.of(stack.getItem(), type);
        if (value == null && !stack.hasTag() && usual == null) return before;
        CompoundTag tag = stack.getOrCreateTag();
        DefaultComponents.write(tag, type, value != null && value.equals(usual) ? null : value, value == null && usual != null);
        if (tag.isEmpty()) stack.setTag(null);
        return before;
    }

    public static @Nullable Object remove(ItemStack stack, DataComponentType type) { return set(stack, type, null); }

    public static DataComponentPatch getComponentsPatch(ItemStack stack) { return stack.hasTag() ? DataComponentPatch.of(stack.getItem(), stack.getTag().copy()) : DataComponentPatch.EMPTY; }

    /** A patch is all that a stack has here. */
    public static void applyComponents(ItemStack stack, DataComponentPatch patch) { stack.setTag(patch.copyTag(stack.getItem())); }

    public static boolean isSameItemSameComponents(ItemStack a, ItemStack b) { return ItemStack.isSameItemSameTags(a, b) || ItemStack.isSameItem(a, b) && a.getItem().canBeDepleted() && getComponentsPatch(a).equals(getComponentsPatch(b)); }

    // ---------------------------------------------------------------- saving

    private static CompoundTag write(ItemStack stack, CompoundTag tag) {
        tag.putString("id", BuiltInRegistries.ITEM.getKey(stack.getItem()).toString());
        tag.putInt("count", stack.getCount());
        if (stack.hasTag() && !stack.getTag().isEmpty()) tag.put("tag", stack.getTag().copy());
        return tag;
    }

    private static ItemStack read(CompoundTag tag) {
        int count = tag.contains("count", Tag.TAG_ANY_NUMERIC) ? tag.getInt("count") : tag.getByte("Count");
        net.minecraft.resources.ResourceLocation id = net.minecraft.resources.ResourceLocation.tryParse(tag.getString("id"));
        Item item = id == null ? Items.AIR : BuiltInRegistries.ITEM.get(id);
        return item == Items.AIR || count <= 0 ? ItemStack.EMPTY : make(item, count, tag.contains("tag", Tag.TAG_COMPOUND) ? tag.getCompound("tag").copy() : null);
    }

    public static Tag save(ItemStack stack, HolderLookup.Provider registries) {
        if (stack.isEmpty()) throw new IllegalStateException("Cannot save an empty stack");
        return write(stack, new CompoundTag());
    }

    public static Tag save(ItemStack stack, HolderLookup.Provider registries, Tag into) {
        if (stack.isEmpty()) throw new IllegalStateException("Cannot save an empty stack");
        return write(stack, ((CompoundTag) into).copy());
    }

    public static Tag saveOptional(ItemStack stack, HolderLookup.Provider registries) { return stack.isEmpty() ? new CompoundTag() : write(stack, new CompoundTag()); }

    public static Optional parse(HolderLookup.Provider registries, Tag tag) {
        ItemStack stack = tag instanceof CompoundTag c ? read(c) : ItemStack.EMPTY;
        if (stack.isEmpty()) Back.LOGGER.warn("Cannot read an item from {}", tag);
        return stack.isEmpty() ? Optional.empty() : Optional.of(stack);
    }

    public static ItemStack parseOptional(HolderLookup.Provider registries, CompoundTag tag) { return tag.isEmpty() ? ItemStack.EMPTY : read(tag); }

    // ---------------------------------------------------------------- the rest

    public static void consume(ItemStack stack, int amount, @Nullable LivingEntity entity) { if (!(entity instanceof Player player) || !player.getAbilities().instabuild) stack.shrink(amount); }

    public static void limitSize(ItemStack stack, int max) { if (!stack.isEmpty() && stack.getCount() > max) stack.setCount(max); }

    public static void enchant(ItemStack stack, Holder enchantment, int level) { stack.enchant((Enchantment) enchantment.value(), level); }

    public static List<Component> getTooltipLines(ItemStack stack, Item$TooltipContext context, @Nullable Player player, TooltipFlag flag) { return stack.getTooltipLines(player, flag); }

    public static void hurtAndBreak(ItemStack stack, int amount, LivingEntity entity, EquipmentSlot slot) { stack.hurtAndBreak(amount, entity, e -> e.broadcastBreakEvent(slot)); }
}
