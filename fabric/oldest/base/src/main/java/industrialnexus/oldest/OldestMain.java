package industrialnexus.oldest;

import net.fabricmc.api.ModInitializer;
import net.minecraft.commands.Commands;

public final class OldestMain implements ModInitializer {
    @Override
    public void onInitialize() {
        net.fabricmc.fabric.api.command.v1.CommandRegistrationCallback.EVENT.register((dispatcher, dedicated) ->
                CommandRegistrationCallback.EVENT.invoker().register(dispatcher, new CommandBuildContext(), dedicated ? Commands.CommandSelection.DEDICATED : Commands.CommandSelection.INTEGRATED));
    }
}
