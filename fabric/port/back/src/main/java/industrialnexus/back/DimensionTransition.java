package industrialnexus.back;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

public record DimensionTransition(ServerLevel newLevel, Vec3 pos, Vec3 speed, float yRot, float xRot, PostDimensionTransition postDimensionTransition) {
    @FunctionalInterface
    public interface PostDimensionTransition { void onTransition(Entity entity); }
}
