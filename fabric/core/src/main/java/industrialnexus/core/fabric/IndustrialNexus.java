package industrialnexus.core.fabric;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;

/** The part of the bundle that is always present. Adds {@code /industrialnexus}, which lists the modules. */
public final class IndustrialNexus implements ModInitializer {
    @Override
    public void onInitialize() {
        CommandRegistrationCallback.EVENT.register((dispatcher, context, selection) -> dispatcher.register(Commands.literal("industrialnexus").executes(command -> {
            Modules.SWITCHES.forEach((id, name) -> command.getSource().sendSuccess(() -> status(id, name), false));
            return 1;
        })));
    }

    private static Component status(String id, String name) {
        return FabricLoader.getInstance().getModContainer(id).filter(mod -> !Modules.isOff(id))
                .map(mod -> Component.literal(name + ": " + mod.getMetadata().getVersion().getFriendlyString()).withStyle(ChatFormatting.GREEN))
                .orElseGet(() -> Component.literal(name + ": off (see the log for the reason)").withStyle(ChatFormatting.GRAY));
    }
}
