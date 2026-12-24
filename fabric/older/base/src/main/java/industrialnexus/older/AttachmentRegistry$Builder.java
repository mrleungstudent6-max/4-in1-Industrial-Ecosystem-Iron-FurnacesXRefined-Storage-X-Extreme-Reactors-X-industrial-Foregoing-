package industrialnexus.older;

import com.mojang.serialization.Codec;
import java.util.function.Supplier;
import net.minecraft.resources.ResourceLocation;

/** The cape of Refined Storage is the only one, and its Fabric version never turns it on. So nothing is saved. */
public final class AttachmentRegistry$Builder<T> {
    public AttachmentRegistry$Builder<T> persistent(Codec<T> codec) { return this; }

    public AttachmentRegistry$Builder<T> copyOnDeath() { return this; }

    public AttachmentRegistry$Builder<T> initializer(Supplier<T> first) { return this; }

    public AttachmentType<T> buildAndRegister(ResourceLocation id) { return new AttachmentType<>(); }
}
