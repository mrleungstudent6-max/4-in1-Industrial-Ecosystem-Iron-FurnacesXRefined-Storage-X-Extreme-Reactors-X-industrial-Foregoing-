package industrialnexus.neo.ext.client;

import com.mojang.blaze3d.vertex.PoseStack;
import industrialnexus.neo.neoforge.client.event.RenderHighlightEvent;
import industrialnexus.neo.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import industrialnexus.neo.neoforge.common.NeoForge;
import industrialnexus.neo.neoforge.common.NeoForgeMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.BlockHitResult;

public final class ClientHooks {
    private ClientHooks() {}

    /** @return true if vanilla should not draw its outline */
    public static boolean outline(LevelRenderer renderer, PoseStack pose) {
        Minecraft minecraft = Minecraft.getInstance();
        return minecraft.hitResult instanceof BlockHitResult hit
                && NeoForge.EVENT_BUS.post(new RenderHighlightEvent.Block(renderer, minecraft.gameRenderer.getMainCamera(), hit, minecraft.getTimer(), pose, minecraft.renderBuffers().bufferSource())).isCanceled();
    }

    public static final IClientFluidTypeExtensions MILK = new IClientFluidTypeExtensions() {
        @Override
        public ResourceLocation getStillTexture() { return ResourceLocation.fromNamespaceAndPath("industrialnexus", "block/milk_still"); }
        @Override
        public ResourceLocation getFlowingTexture() { return ResourceLocation.fromNamespaceAndPath("industrialnexus", "block/milk_flowing"); }
    };
}
