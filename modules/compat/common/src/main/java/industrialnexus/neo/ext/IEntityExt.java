package industrialnexus.neo.ext;

import industrialnexus.neo.neoforge.attachment.AttachmentType;
import industrialnexus.neo.neoforge.capabilities.EntityCapability;
import industrialnexus.neo.neoforge.common.util.ValueIOSerializable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import org.jspecify.annotations.Nullable;

import java.util.function.Supplier;

/** Methods that NeoForge adds to entities. */
public interface IEntityExt {
    default EntityData nexus$data() { throw new AssertionError(); }

    default CompoundTag getPersistentData() { return nexus$data().persistent; }

    default <T extends ValueIOSerializable> T getData(AttachmentType<T> type) { return nexus$data().get(type); }

    default <T extends ValueIOSerializable> T getData(Supplier<AttachmentType<T>> type) { return getData(type.get()); }

    default <T, C extends @Nullable Object> @Nullable T getCapability(EntityCapability<T, C> capability, C context) { return capability.getCapability((Entity) this, context); }

    /** @return the list that takes the drops now, or null */
    default java.util.@Nullable Collection<net.minecraft.world.entity.item.ItemEntity> captureDrops() { return null; }

    default java.util.@Nullable Collection<net.minecraft.world.entity.item.ItemEntity> captureDrops(java.util.@Nullable Collection<net.minecraft.world.entity.item.ItemEntity> into) { return ((DropCapture) this).nexus$capture(into); }
}
