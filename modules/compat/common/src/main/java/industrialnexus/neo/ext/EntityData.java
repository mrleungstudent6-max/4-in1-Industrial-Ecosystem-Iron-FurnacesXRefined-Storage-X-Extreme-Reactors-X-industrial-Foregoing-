package industrialnexus.neo.ext;

import industrialnexus.neo.neoforge.attachment.AttachmentType;
import industrialnexus.neo.neoforge.common.util.ValueIOSerializable;
import industrialnexus.neo.neoforge.registries.NeoForgeRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import java.util.IdentityHashMap;
import java.util.Map;

/** What the bundled mods keep on an entity. */
public final class EntityData {
    public CompoundTag persistent = new CompoundTag();
    private final Map<AttachmentType<?>, ValueIOSerializable> attachments = new IdentityHashMap<>();

    @SuppressWarnings("unchecked")
    public <T extends ValueIOSerializable> T get(AttachmentType<T> type) { return (T) attachments.computeIfAbsent(type, AttachmentType::create); }

    public void save(ValueOutput output) {
        if (!persistent.isEmpty()) output.store("industrialnexus:persistent", CompoundTag.CODEC, persistent);
        if (attachments.isEmpty()) return;
        ValueOutput child = output.child("industrialnexus:attachments");
        attachments.forEach((type, value) -> value.serialize(child.child(NeoForgeRegistries.ATTACHMENT_TYPES.getKey(type).toString())));
    }

    public void load(ValueInput input) {
        persistent = input.read("industrialnexus:persistent", CompoundTag.CODEC).orElseGet(CompoundTag::new);
        attachments.clear();
        input.child("industrialnexus:attachments").ifPresent(child -> {
            for (AttachmentType<?> type : NeoForgeRegistries.ATTACHMENT_TYPES) child.child(NeoForgeRegistries.ATTACHMENT_TYPES.getKey(type).toString()).ifPresent(data -> get(type).deserialize(data));
        });
    }

    /** A player who died or came back from the End gets a new entity. */
    public void copyFrom(EntityData old, boolean death) {
        if (!death) persistent = old.persistent;
        old.attachments.forEach((type, value) -> { if (!death || type.copyOnDeath()) attachments.put(type, value); });
    }
}
