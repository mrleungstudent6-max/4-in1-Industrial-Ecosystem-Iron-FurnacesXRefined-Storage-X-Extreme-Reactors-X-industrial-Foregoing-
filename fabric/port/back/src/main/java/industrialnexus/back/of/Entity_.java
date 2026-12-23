package industrialnexus.back.of;

import industrialnexus.back.DimensionTransition;
import net.fabricmc.fabric.api.dimension.v1.FabricDimensions;
import net.minecraft.core.RegistryAccess;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.portal.PortalInfo;
import org.jetbrains.annotations.Nullable;

public final class Entity_ {
    private Entity_() {}

    public static RandomSource getRandom(Entity entity) { return entity.level().random; }

    public static RegistryAccess registryAccess(Entity entity) { return entity.level().registryAccess(); }

    public static void igniteForSeconds(Entity entity, float seconds) { entity.setSecondsOnFire((int) Math.ceil(seconds)); }

    public static @Nullable Entity changeDimension(Entity entity, DimensionTransition to) {
        Entity moved = FabricDimensions.teleport(entity, to.newLevel(), new PortalInfo(to.pos(), to.speed(), to.yRot(), to.xRot()));
        if (moved != null) to.postDimensionTransition().onTransition(moved);
        return moved;
    }
}
