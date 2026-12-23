package industrialnexus.neo.ext;

import industrialnexus.neo.neoforge.capabilities.EntityCapability;
import industrialnexus.neo.neoforge.attachment.AttachmentType;
import industrialnexus.neo.neoforge.registries.DeferredHolder;
import java.util.Collection;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import org.jetbrains.annotations.Nullable;

/** Methods that NeoForge adds to entities. */
public interface IEntityExt {
    default EntityData nexus$data() { throw new AssertionError(); }

    default <T> T getData(AttachmentType<T> type) { return nexus$data().get(type); }

    @SuppressWarnings("unchecked")
    default <T> T getData(DeferredHolder<AttachmentType<?>, AttachmentType<T>> type) { return nexus$data().get(type.get()); }

    default CompoundTag getPersistentData() { return nexus$data().persistent; }

    default <T, C> @Nullable T getCapability(EntityCapability<T, C> capability, C context) { return capability.getCapability((Entity) this, context); }

    default <T> @Nullable T getCapability(EntityCapability<T, Void> capability) { return capability.getCapability((Entity) this, null); }

    /** @return the list that takes the drops now, or null */
    default @Nullable Collection<ItemEntity> captureDrops() { return null; }

    default @Nullable Collection<ItemEntity> captureDrops(@Nullable Collection<ItemEntity> into) { return ((DropCapture) this).nexus$capture(into); }
}
