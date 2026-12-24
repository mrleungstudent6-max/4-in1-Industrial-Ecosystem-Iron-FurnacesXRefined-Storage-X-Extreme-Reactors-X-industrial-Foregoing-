package industrialnexus.extremereactors.mekanism;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

import java.util.function.BooleanSupplier;

/** Mekanism only exists for NeoForge. The port stays registered so that all loaders have the same blocks, but it is hidden. */
public final class Mekanism {
    private Mekanism() {
    }

    public static boolean works() {
        return false;
    }

    public static void capabilities(RegisterCapabilitiesEvent event) {
    }

    static BooleanSupplier outside(ServerLevel level, BlockPos pos, Direction side) {
        return () -> false;
    }
}
