package industrialnexus.core.fabric;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v1.CommandRegistrationCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextComponent;

/** The part of the bundle that is always present. Adds {@code /industrialnexus}, which lists the modules. */
public final class IndustrialNexus implements ModInitializer {
    @Override
    public void onInitialize() {
        CommandRegistrationCallback.EVENT.register((dispatcher, dedicated) -> dispatcher.register(Commands.literal("industrialnexus").executes(command -> {
            Modules.SWITCHES.forEach((id, name) -> command.getSource().sendSuccess(status(id, name), false));
            return 1;
        })));
    }

    private static Component status(String id, String name) {
        return FabricLoader.getInstance().getModContainer(id).filter(mod -> !Modules.isOff(id))
                .<Component>map(mod -> new TextComponent(name + ": " + mod.getMetadata().getVersion().getFriendlyString()).withStyle(ChatFormatting.GREEN))
                .orElseGet(() -> new TextComponent(name + ": off (see the log for the reason)").withStyle(ChatFormatting.GRAY));
    }
}
