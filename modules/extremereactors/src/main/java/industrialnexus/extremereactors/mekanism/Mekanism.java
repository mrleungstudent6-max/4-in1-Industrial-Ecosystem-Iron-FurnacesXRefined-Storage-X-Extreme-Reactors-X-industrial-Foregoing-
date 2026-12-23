package industrialnexus.extremereactors.mekanism;

import com.mojang.logging.LogUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import org.slf4j.Logger;

import java.util.function.BooleanSupplier;

/**
 * The only way to the classes that use Mekanism. This class must not name any of them itself: Java looks for them when it loads this one. If its API is not the known one, only the
 * port stops working.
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
                for (String name : new String[]{"chemical.IChemicalHandler", "recipes.RotaryRecipe"}) {
                    Class.forName("mekanism.api." + name, false, Mekanism.class.getClassLoader());
                }
                Chemicals.register(event);
            } catch (LinkageError | ReflectiveOperationException | RuntimeException e) {
                failed(e);
            }
        }
    }

    /** Whether there is something that takes chemicals next to the port. */
    static BooleanSupplier outside(ServerLevel level, BlockPos pos, Direction side) {
        return works ? Chemicals.outside(level, pos, side) : () -> false;
    }
}
