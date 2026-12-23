package industrialnexus.neo.neoforge.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.item.ItemDisplayContext;

public final class ClientHooks {
    private ClientHooks() {}

    public static BakedModel handleCameraTransforms(PoseStack pose, BakedModel model, ItemDisplayContext context, boolean leftHand) { return model.applyTransform(context, pose, leftHand); }
}
