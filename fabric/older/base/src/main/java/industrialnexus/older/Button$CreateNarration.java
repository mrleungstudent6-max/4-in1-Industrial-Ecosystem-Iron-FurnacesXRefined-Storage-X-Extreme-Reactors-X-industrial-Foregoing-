package industrialnexus.older;

import java.util.function.Supplier;
import net.minecraft.network.chat.MutableComponent;

/** What is read out for a button. This version asks the button itself. */
public interface Button$CreateNarration {
    MutableComponent createNarrationMessage(Supplier<MutableComponent> usual);
}
