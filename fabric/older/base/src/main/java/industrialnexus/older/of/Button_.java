package industrialnexus.older.of;

import industrialnexus.older.Button$Builder;
import industrialnexus.older.Button$CreateNarration;
import java.util.function.Supplier;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

public final class Button_ {
    public static final Button$CreateNarration DEFAULT_NARRATION = Supplier::get;

    private Button_() {}

    public static Button$Builder builder(Component text, Button.OnPress press) { return new Button$Builder(text, press); }
}
