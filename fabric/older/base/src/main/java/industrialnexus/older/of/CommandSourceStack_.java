package industrialnexus.older.of;

import java.util.function.Supplier;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;

public final class CommandSourceStack_ {
    private CommandSourceStack_() {}

    public static void sendSuccess(CommandSourceStack source, Supplier message, boolean log) { source.sendSuccess((Component) message.get(), log); }
}
