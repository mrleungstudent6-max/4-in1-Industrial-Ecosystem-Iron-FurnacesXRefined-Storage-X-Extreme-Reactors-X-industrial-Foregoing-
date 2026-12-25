// Written for Industrial Nexus (2026-12).
package industrialnexus.transfer;

import industrialnexus.storage.TagValueInput;
import industrialnexus.storage.TagValueOutput;
import industrialnexus.storage.ValueIOSerializable;
import java.util.function.Supplier;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.attachment.IAttachmentHolder;
import net.neoforged.neoforge.attachment.IAttachmentSerializer;

/** Lets NeoForge save the data that the bundled mods attach to players. */
public final class Attachments {
    private Attachments() { }

    public static <T extends ValueIOSerializable> AttachmentType.Builder<T> serializable(Supplier<T> factory) {
        return AttachmentType.builder(factory).serialize(new IAttachmentSerializer<CompoundTag, T>() {
            @Override
            public T read(IAttachmentHolder holder, CompoundTag tag, HolderLookup.Provider registries) {
                T value = factory.get();
                value.deserialize(TagValueInput.create(registries, tag));
                return value;
            }

            @Override
            public CompoundTag write(T value, HolderLookup.Provider registries) {
                TagValueOutput output = TagValueOutput.create(registries);
                value.serialize(output);
                return output.buildResult();
            }
        });
    }
}
