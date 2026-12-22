package industrialnexus.neo.neoforge.attachment;

import industrialnexus.neo.neoforge.common.util.ValueIOSerializable;
import net.minecraft.world.entity.Entity;

import java.util.function.Supplier;

/** Extra data of an entity that is saved with it. */
public final class AttachmentType<T extends ValueIOSerializable> {
    private final Supplier<T> factory;
    private final boolean copyOnDeath;

    private AttachmentType(Supplier<T> factory, boolean copyOnDeath) {
        this.factory = factory;
        this.copyOnDeath = copyOnDeath;
    }

    public static <T extends ValueIOSerializable> Builder<T> serializable(Supplier<T> factory) { return new Builder<>(factory); }

    public T create() { return factory.get(); }

    public boolean copyOnDeath() { return copyOnDeath; }

    public static final class Builder<T extends ValueIOSerializable> {
        private final Supplier<T> factory;
        private boolean copyOnDeath;

        private Builder(Supplier<T> factory) { this.factory = factory; }

        public Builder<T> copyOnDeath() {
            copyOnDeath = true;
            return this;
        }

        public AttachmentType<T> build() { return new AttachmentType<>(factory, copyOnDeath); }
    }
}
