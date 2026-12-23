package industrialnexus.back.of;

import com.mojang.blaze3d.vertex.PoseStack;
import org.joml.Matrix4f;

public final class PoseStack_ {
    private PoseStack_() {}

    public static void mulPose(PoseStack stack, Matrix4f matrix) { stack.mulPoseMatrix(matrix); }
}
