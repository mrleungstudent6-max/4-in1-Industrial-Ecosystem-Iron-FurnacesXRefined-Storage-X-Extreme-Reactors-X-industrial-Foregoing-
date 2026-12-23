package industrialnexus.extremereactors.mekanism;

import com.mojang.logging.LogUtils;
import industrialnexus.neo.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraftforge.fml.ModList;
import org.slf4j.Logger;

import java.util.function.BooleanSupplier;

/** The only way to the classes that use Mekanism. If its API is not the known one, only the port stops working. */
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
                Chemicals.init();
            } catch (LinkageError | RuntimeException e) {
                failed(e);
            }
        }
    }

    /** Whether there is something that takes gases next to the port. */
    static BooleanSupplier outside(ServerLevel level, BlockPos pos, Direction side) {
        return () -> works && level.isLoaded(pos) && Chemicals.isAt(level.getBlockEntity(pos), side);
    }
}
