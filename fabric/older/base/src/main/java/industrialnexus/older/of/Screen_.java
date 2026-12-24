package industrialnexus.older.of;

import industrialnexus.older.Tooltips;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

public final class Screen_ {
    private Screen_() {}

    public static Minecraft getMinecraft(Screen screen) { return Minecraft.getInstance(); }

    public static List getTooltipFromItem(Minecraft game, ItemStack stack) {
        return stack.getTooltipLines(game.player, game.options.advancedItemTooltips ? TooltipFlag.Default.ADVANCED : TooltipFlag.Default.NORMAL);
    }

    @SuppressWarnings("unchecked")
    public static void setTooltipForNextRenderPass(Screen screen, List lines) { Tooltips.later(lines); }
}
