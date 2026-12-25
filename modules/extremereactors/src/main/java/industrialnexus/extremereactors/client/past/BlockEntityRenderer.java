// Written for Industrial Nexus (2026-12).
package industrialnexus.extremereactors.client.past;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** A block entity renderer in two steps, as later versions of Minecraft have it: take what is needed, then draw it. Here both happen at once. */
public interface BlockEntityRenderer<T extends BlockEntity, S extends BlockEntityRenderState> extends net.minecraft.client.renderer.blockentity.BlockEntityRenderer<T> {
    S createRenderState();

    default void extractRenderState(T entity, S state, float partial, Vec3 camera, @Nullable CrumblingOverlay crumbling) {
        state.take(entity);
    }

    void submit(S state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera);

    @Override
    default void render(T entity, float partial, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        S state = createRenderState();
        extractRenderState(entity, state, partial, Minecraft.getInstance().gameRenderer.getMainCamera().getPosition(), null);
        submit(state, pose, new SubmitNodeCollector(buffers), new CameraRenderState(Minecraft.getInstance().gameRenderer.getMainCamera()));
    }
}
