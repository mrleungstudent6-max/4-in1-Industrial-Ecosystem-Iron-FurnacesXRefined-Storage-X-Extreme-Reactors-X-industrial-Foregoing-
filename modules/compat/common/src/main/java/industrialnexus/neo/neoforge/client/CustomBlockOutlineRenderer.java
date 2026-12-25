package industrialnexus.neo.neoforge.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.BlockOutlineRenderState;
import net.minecraft.client.renderer.state.level.LevelRenderState;

/** Draws something with, or in place of, the outline of a block. */
public interface CustomBlockOutlineRenderer {
    /** @return true to leave out the normal outline */
    boolean render(BlockOutlineRenderState state, SubmitNodeCollector collector, PoseStack poseStack, LevelRenderState levelState);
}
