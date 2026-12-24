package industrialnexus.neo.ext;

import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;

/** Vanilla has no box for what a block entity draws; renderers that need more than their block say that they draw off screen. */
public interface IBlockEntityRendererExt<T extends BlockEntity> {
    default AABB getRenderBoundingBox(T entity) { return new AABB(entity.getBlockPos()); }
}
