package industrialnexus.back;

import com.mojang.serialization.Codec;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/** What makes a stack differ from others of the same item or fluid: all of its NBT. It is not changed by anyone. */
public final class DataComponentPatch {
    public static final DataComponentPatch EMPTY = new DataComponentPatch(null);
    public static final Codec<DataComponentPatch> CODEC = CompoundTag.CODEC.xmap(DataComponentPatch::of, patch -> patch.isEmpty() ? new CompoundTag() : patch.tag);
    public static final StreamCodec<Object, DataComponentPatch> STREAM_CODEC = ByteBufCodecs.simple((buf, patch) -> buf.writeNbt(patch.tag), buf -> of(buf.readAnySizeNbt()));
    private final @Nullable CompoundTag tag;

    DataComponentPatch(@Nullable CompoundTag tag) { this.tag = tag; }

    public static DataComponentPatch of(@Nullable CompoundTag tag) { return tag == null || tag.isEmpty() ? EMPTY : new DataComponentPatch(tag); }

    /** New tools say that they are not damaged, which newer versions do not count as a difference. */
    public static DataComponentPatch of(Item item, @Nullable CompoundTag tag) {
        if (tag == null || !item.canBeDepleted() || !tag.contains(ItemStack.TAG_DAMAGE) || tag.getInt(ItemStack.TAG_DAMAGE) != 0) return of(tag);
        CompoundTag rest = tag.copy();
        rest.remove(ItemStack.TAG_DAMAGE);
        return of(rest);
    }

    /** The NBT that a stack of the item has here. */
    public @Nullable CompoundTag copyTag(Item item) {
        if (!item.canBeDepleted() || tag != null && tag.contains(ItemStack.TAG_DAMAGE)) return isEmpty() ? null : copyTag();
        CompoundTag all = tag == null ? new CompoundTag() : tag.copy();
        all.putInt(ItemStack.TAG_DAMAGE, 0);
        return all;
    }

    public @Nullable CompoundTag tag() { return tag; }

    public @Nullable CompoundTag copyTag() { return tag == null ? null : tag.copy(); }

    public boolean isEmpty() { return tag == null || tag.isEmpty(); }

    public Set<Map.Entry<DataComponentType<?>, Optional<?>>> entrySet() {
        Map<DataComponentType<?>, Optional<?>> result = new LinkedHashMap<>();
        Components.all(tag).forEach((type, value) -> result.put(type, Optional.of(value)));
        return result.entrySet();
    }

    @Override
    public boolean equals(Object o) { return o instanceof DataComponentPatch p && (isEmpty() ? p.isEmpty() : tag.equals(p.tag)); }

    @Override
    public int hashCode() { return isEmpty() ? 0 : tag.hashCode(); }

    @Override
    public String toString() { return isEmpty() ? "{}" : tag.toString(); }
}
