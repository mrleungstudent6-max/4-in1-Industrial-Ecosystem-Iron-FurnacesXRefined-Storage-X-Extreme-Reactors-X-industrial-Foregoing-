package industrialnexus.core.forge;

import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextComponent;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;

/** The part of the bundle that is always present. Adds {@code /industrialnexus}, which lists the modules. */
@Mod("industrialnexus")
public final class IndustrialNexus {
    private static final Map<String, String> MODULES = new LinkedHashMap<>();

    static {
        MODULES.put("ironfurnaces", "Iron Furnaces");
        MODULES.put("refinedstorage", "Refined Storage 2");
        MODULES.put("industrialforegoing", "Industrial Foregoing");
        MODULES.put("bigreactors", "Extreme Reactors 2 (unofficial rewrite)");
    }

    public IndustrialNexus() {
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener((RegisterCommandsEvent event) -> {
            event.getDispatcher().register(Commands.literal("industrialnexus").executes(command -> {
                MODULES.forEach((id, name) -> command.getSource().sendSuccess(status(id, name), false));
                return 1;
            }));
        });
    }

    private static Component status(String id, String name) {
        var file = ModList.get().getModFileById(id);
        return file == null ? new TextComponent(name + ": off (see the log for the reason)").withStyle(ChatFormatting.GRAY)
                : new TextComponent(name + ": " + file.versionString()).withStyle(ChatFormatting.GREEN);
    }
}
