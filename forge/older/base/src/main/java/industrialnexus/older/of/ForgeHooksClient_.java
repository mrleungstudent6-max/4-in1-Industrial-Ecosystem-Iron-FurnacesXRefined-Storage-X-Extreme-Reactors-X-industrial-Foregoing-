package industrialnexus.older.of;

import java.util.List;
import java.util.Optional;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.ForgeHooksClient;

public final class ForgeHooksClient_ {
    private ForgeHooksClient_() {}

    public static List<ClientTooltipComponent> gatherTooltipComponents(ItemStack stack, List<? extends FormattedText> lines, Optional<TooltipComponent> image, int x, int width, int height, Font font) {
        return ForgeHooksClient.gatherTooltipComponents(stack, lines, image, x, width, height, null, font);
    }
}
