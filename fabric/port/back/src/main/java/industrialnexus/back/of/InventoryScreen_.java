package industrialnexus.back.of;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class InventoryScreen_ {
    private InventoryScreen_() {}

    public static void renderEntityInInventory(GuiGraphics graphics, float x, float y, float scale, Vector3f move, Quaternionf pose, @Nullable Quaternionf camera, LivingEntity entity) {
        graphics.pose().pushPose();
        // The same move, which came after the turn and the scale.
        graphics.pose().translate(x, y, 0);
        graphics.pose().translate(move.x * scale, move.y * scale, 0);
        InventoryScreen.renderEntityInInventory(graphics, 0, 0, Math.round(scale), pose, camera, entity);
        graphics.pose().popPose();
    }
}
