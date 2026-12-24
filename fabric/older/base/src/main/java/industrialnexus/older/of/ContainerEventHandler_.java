package industrialnexus.older.of;

import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.events.ContainerEventHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;
import org.jetbrains.annotations.Nullable;

public final class ContainerEventHandler_ {
    private ContainerEventHandler_() {}

    /** Newer versions also tell the two that something changed for them. */
    public static void setFocused(ContainerEventHandler screen, @Nullable GuiEventListener to) {
        GuiEventListener was = screen.getFocused();
        if (was != to && was instanceof EditBox box) box.setFocus(false);
        screen.setFocused(to);
        if (to instanceof EditBox box) box.setFocus(true);
    }
}
