package industrialnexus.back;

import com.mojang.serialization.Codec;
import java.util.function.Consumer;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;

public final class CustomData {
    public static final CustomData EMPTY = new CustomData(new CompoundTag());
    public static final Codec<CustomData> CODEC = CompoundTag.CODEC.xmap(CustomData::new, data -> data.tag);
    public static final StreamCodec<Object, CustomData> STREAM_CODEC = ByteBufCodecs.simple((buf, data) -> buf.writeNbt(data.tag), buf -> new CustomData(buf.readNbt()));
    private final CompoundTag tag;

    private CustomData(CompoundTag tag) { this.tag = tag; }

    public static CustomData of(CompoundTag tag) { return new CustomData(tag.copy()); }

    static CustomData view(CompoundTag tag) { return new CustomData(tag); }

    public static void update(DataComponentType<CustomData> type, ItemStack stack, Consumer<CompoundTag> change) {
        CustomData before = industrialnexus.back.of.ItemStack_.get(stack, type) instanceof CustomData d ? d : EMPTY;
        CompoundTag tag = before.copyTag();
        change.accept(tag);
        industrialnexus.back.of.ItemStack_.set(stack, type, tag.isEmpty() ? null : new CustomData(tag));
    }

    public CompoundTag copyTag() { return tag.copy(); }

    public CompoundTag getUnsafe() { return tag; }

    public boolean isEmpty() { return tag.isEmpty(); }

    public boolean loadInto(BlockEntity entity, HolderLookup.Provider registries) {
        CompoundTag before = entity.saveWithoutMetadata(), after = before.copy().merge(tag);
        after.remove("id");
        after.remove("x");
        after.remove("y");
        after.remove("z");
        if (after.equals(before)) return false;
        entity.load(after);
        entity.setChanged();
        return true;
    }

    @Override
    public boolean equals(Object o) { return o instanceof CustomData d && d.tag.equals(tag); }

    @Override
    public int hashCode() { return tag.hashCode(); }

    @Override
    public String toString() { return tag.toString(); }
}
