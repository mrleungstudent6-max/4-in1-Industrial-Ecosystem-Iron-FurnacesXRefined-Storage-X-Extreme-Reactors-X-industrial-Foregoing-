package industrialnexus.extremereactors.mekanism;

import com.mojang.logging.LogUtils;
import industrialnexus.extremereactors.Content;
import industrialnexus.extremereactors.PartType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.capabilities.BlockCapabilityCache;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import org.slf4j.Logger;

import java.util.function.BooleanSupplier;

/**
 * The only way to the classes that use Mekanism. Mekanism has not been released for this version of Minecraft, so its API may
 * still change; in that case only the port stops working.
 */
public final class Mekanism {
    static final Logger LOGGER = LogUtils.getLogger();
    private static boolean works = ModList.get().isLoaded("mekanism");

    private Mekanism() {
    }

    public static boolean works() {
        return works;
    }

    static void failed(Throwable error) {
        works = false;
        LOGGER.error("This version of Mekanism is not supported: the Mekanism port of Extreme Reactors does nothing.", error);
    }

    public static void capabilities(RegisterCapabilitiesEvent event) {
        if (works) {
            try {
                // Checked first: the same capability with another type would make Mekanism itself fail.
                for (String name : new String[]{"chemical.ChemicalResource", "recipes.RotaryRecipe"}) {
                    Class.forName("mekanism.api." + name, false, Mekanism.class.getClassLoader());
                }
                event.registerBlockEntity(Chemicals.CAPABILITY, Content.entityType(PartType.MEKANISM_PORT), (part, side) ->
                        works && part.machine() != null && (side == null || side == part.facing()) ? new Chemicals((MekanismPortEntity) part) : null);
            } catch (LinkageError | ReflectiveOperationException | RuntimeException e) {
                failed(e);
            }
        }
    }

    /** Whether there is something that takes chemicals next to the port. */
    static BooleanSupplier outside(ServerLevel level, BlockPos pos, Direction side) {
        if (!works) {
            return () -> false;
        }
        var cache = BlockCapabilityCache.create(Chemicals.CAPABILITY, level, pos, side);
        return () -> cache.getCapability() != null;
    }
}
