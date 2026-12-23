package industrialnexus.back.of;

import industrialnexus.back.DimensionTransition;
import java.util.function.Function;
import net.minecraft.core.RegistryAccess;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.common.util.ITeleporter;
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
        Entity moved = entity.changeDimension(to.newLevel(), new ITeleporter() {
            @Override
            public PortalInfo getPortalInfo(Entity traveller, ServerLevel level, Function<ServerLevel, PortalInfo> usual) { return new PortalInfo(to.pos(), to.speed(), to.yRot(), to.xRot()); }

            @Override
            public Entity placeEntity(Entity traveller, ServerLevel from, ServerLevel level, float yaw, Function<Boolean, Entity> place) { return place.apply(false); }

            @Override
            public boolean playTeleportSound(ServerPlayer player, ServerLevel from, ServerLevel level) { return false; }
        });
        if (moved != null) to.postDimensionTransition().onTransition(moved);
        return moved;
    }
}
