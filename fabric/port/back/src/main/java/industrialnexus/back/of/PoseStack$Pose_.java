package industrialnexus.back.of;

import com.mojang.blaze3d.vertex.PoseStack;

public final class PoseStack$Pose_ {
    private PoseStack$Pose_() {}

    public static PoseStack.Pose copy(PoseStack.Pose pose) {
        PoseStack stack = new PoseStack();
        stack.last().pose().set(pose.pose());
        stack.last().normal().set(pose.normal());
        return stack.last();
    }
}
