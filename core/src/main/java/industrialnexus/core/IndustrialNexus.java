package industrialnexus.core;

import java.util.LinkedHashMap;
import java.util.Map;

import net.minecraft.ChatFormatting;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

/**
 * The part of the bundle that is always present. Adds {@code /industrialnexus}, which lists the modules.
 */
@Mod(IndustrialNexus.MOD_ID)
public final class IndustrialNexus {
    public static final String MOD_ID = "industrialnexus";

    private static final Map<String, String> MODULES = new LinkedHashMap<>();

    static {
        MODULES.put("ironfurnaces", "Iron Furnaces");
        MODULES.put("refinedstorage", "Refined Storage 2");
        MODULES.put("industrialforegoing", "Industrial Foregoing");
        MODULES.put("bigreactors", "Extreme Reactors 2 (unofficial rewrite)");
    }

    public IndustrialNexus() {
        NeoForge.EVENT_BUS.addListener(IndustrialNexus::registerCommands);
    }

    private static void registerCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal(MOD_ID).executes(context -> {
            MODULES.forEach((id, name) -> context.getSource().sendSuccess(() -> status(id, name), false));
            return 1;
        }));
    }

    private static Component status(String modId, String name) {
        return ModList.get().getModContainerById(modId)
                .map(mod -> Component.literal(name + ": " + mod.getModInfo().getVersion()).withStyle(ChatFormatting.GREEN))
                .orElseGet(() -> Component.literal(name + ": off (see the log for the reason)").withStyle(ChatFormatting.GRAY));
    }
}
