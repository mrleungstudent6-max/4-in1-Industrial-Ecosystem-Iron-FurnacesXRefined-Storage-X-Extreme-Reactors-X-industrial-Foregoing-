package industrialnexus.storage;

import net.minecraft.core.BlockPos;
import net.minecraft.world.Container;
import net.minecraft.world.Containers;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** A block entity that is told, on the server, that its block goes. Minecraft tells every block entity from 1.21.5 on. */
public interface RemovalAware {
    ThreadLocal<Boolean> QUIET = ThreadLocal.withInitial(() -> false);

    /** Does what replaces a block whose contents move to the new one: nothing falls out of the old one. */
    static void quietly(Runnable change) {
        QUIET.set(true);
        try {
            change.run();
        } finally {
            QUIET.set(false);
        }
    }

    default void preRemoveSideEffects(BlockPos pos, BlockState state) {
        if (this instanceof Container container && ((BlockEntity) this).getLevel() != null) Containers.dropContents(((BlockEntity) this).getLevel(), pos, container);
    }
}
