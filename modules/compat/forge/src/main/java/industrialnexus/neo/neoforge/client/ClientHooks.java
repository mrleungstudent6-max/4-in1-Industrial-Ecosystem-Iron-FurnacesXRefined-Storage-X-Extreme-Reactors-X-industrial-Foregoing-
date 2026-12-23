package industrialnexus.neo.neoforge.client;

import java.util.List;
import java.util.Optional;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.ForgeHooksClient;

public final class ClientHooks {
    private ClientHooks() {}

    public static List<ClientTooltipComponent> gatherTooltipComponents(ItemStack stack, List<? extends Component> lines, Optional<TooltipComponent> image, int mouseX, int screenWidth, int screenHeight, Font font) {
        return ForgeHooksClient.gatherTooltipComponents(stack, lines, image, mouseX, screenWidth, screenHeight, font);
    }

    public static net.minecraft.client.resources.model.BakedModel handleCameraTransforms(com.mojang.blaze3d.vertex.PoseStack pose, net.minecraft.client.resources.model.BakedModel model, net.minecraft.world.item.ItemDisplayContext context, boolean leftHand) {
        return model.applyTransform(context, pose, leftHand);
    }
}
