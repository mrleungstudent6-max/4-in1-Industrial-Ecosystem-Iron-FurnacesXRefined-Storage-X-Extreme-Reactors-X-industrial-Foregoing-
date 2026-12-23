package industrialnexus.neo.forge.mixin;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.common.extensions.IForgeBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

/** NeoForge asks the renderer how far it draws, Forge asks the block entity. */
@Mixin(value = BlockEntity.class, priority = 900)
public abstract class BlockEntityMixin implements IForgeBlockEntity {
    /** Mixin cannot write a call of the interface's own method, which this replaces. */
    @Unique
    private static final MethodHandle NEXUS$FORGE = nexus$forge();

    @Unique
    private static MethodHandle nexus$forge() {
        try {
            return MethodHandles.lookup().findSpecial(IForgeBlockEntity.class, "getRenderBoundingBox", MethodType.methodType(AABB.class), BlockEntity.class);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    @Override
    public AABB getRenderBoundingBox() {
        BlockEntity self = (BlockEntity) (Object) this;
        AABB box = industrialnexus.neo.forge.client.ForgeClient.bounds(self);
        if (box != null) return box;
        try {
            return (AABB) NEXUS$FORGE.invokeExact(self);
        } catch (RuntimeException | Error e) {
            throw e;
        } catch (Throwable e) {
            throw new IllegalStateException(e);
        }
    }
}
