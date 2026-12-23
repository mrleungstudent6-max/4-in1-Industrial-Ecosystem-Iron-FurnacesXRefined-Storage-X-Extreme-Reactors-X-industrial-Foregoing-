package industrialnexus.neo.ext;

import industrialnexus.neo.neoforge.attachment.AttachmentType;
import industrialnexus.neo.neoforge.common.util.INBTSerializable;
import industrialnexus.neo.neoforge.registries.NeoForgeRegistries;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;

/** What the bundled mods keep on an entity. */
public final class EntityData {
    private static final String KEY = "industrialnexus:persistent", ATTACHMENTS = "industrialnexus:attachments";
    public CompoundTag persistent = new CompoundTag();
    private Map<AttachmentType<?>, Object> attachments = new LinkedHashMap<>();

    @SuppressWarnings("unchecked")
    public <T> T get(AttachmentType<T> type) { return (T) attachments.computeIfAbsent(type, t -> t.initial.get()); }

    public void set(AttachmentType<?> type, Object value) { attachments.put(type, value); }

    public Map<AttachmentType<?>, Object> attachments() { return attachments; }

    @SuppressWarnings("unchecked")
    private static <T> Tag write(AttachmentType<T> type, Object value, HolderLookup.Provider registries) {
        if (type.codec != null) return type.codec.encodeStart(registries.createSerializationContext(NbtOps.INSTANCE), (T) value).result().orElse(null);
        return value instanceof INBTSerializable<?> own ? own.serializeNBT(registries) : null;
    }

    public void save(CompoundTag output, HolderLookup.Provider registries) {
        if (!persistent.isEmpty()) output.put(KEY, persistent.copy());
        CompoundTag saved = new CompoundTag();
        attachments.forEach((type, value) -> {
            Tag tag = write(type, value, registries);
            if (tag != null) saved.put(NeoForgeRegistries.ATTACHMENT_TYPES.getKey(type).toString(), tag);
        });
        if (!saved.isEmpty()) output.put(ATTACHMENTS, saved);
    }

    @SuppressWarnings("unchecked")
    public void load(CompoundTag input, HolderLookup.Provider registries) {
        persistent = input.contains(KEY, Tag.TAG_COMPOUND) ? input.getCompound(KEY).copy() : new CompoundTag();
        attachments = new LinkedHashMap<>();
        CompoundTag saved = input.getCompound(ATTACHMENTS);
        for (String name : saved.getAllKeys()) {
            AttachmentType<?> type = NeoForgeRegistries.ATTACHMENT_TYPES.get(ResourceLocation.tryParse(name));
            if (type == null) continue;
            if (type.codec != null) type.codec.parse(registries.createSerializationContext(NbtOps.INSTANCE), saved.get(name)).result().ifPresent(value -> set(type, value));
            else if (get(type) instanceof INBTSerializable<?> own) ((INBTSerializable<Tag>) own).deserializeNBT(registries, saved.get(name));
        }
    }

    /** A player who died or came back from the End gets a new entity. NeoForge does not keep this data after a death either. */
    public void copyFrom(EntityData old, boolean death) {
        if (death) return;
        persistent = old.persistent;
        attachments = old.attachments;
    }
}
