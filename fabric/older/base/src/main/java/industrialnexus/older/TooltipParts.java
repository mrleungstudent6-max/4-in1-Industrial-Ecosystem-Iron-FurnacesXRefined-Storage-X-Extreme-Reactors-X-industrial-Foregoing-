package industrialnexus.older;

import java.util.function.Function;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import org.jetbrains.annotations.Nullable;

/** What a tooltip shows besides text. The loader knows the kinds that mods have. */
public final class TooltipParts {
    public static volatile Function<TooltipComponent, @Nullable ClientTooltipComponent> mods = part -> null;

    private TooltipParts() {}

    public static ClientTooltipComponent of(TooltipComponent part) {
        ClientTooltipComponent own = mods.apply(part);
        return own != null ? own : ClientTooltipComponent.create(part);
    }
}
