package industrialnexus.extremereactors.mekanism;

import industrialnexus.extremereactors.entity.PartEntity;
import industrialnexus.extremereactors.machine.FluidUser;
import industrialnexus.extremereactors.machine.Tank;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.function.BooleanSupplier;

/** Gives out the vapor of a reactor as a chemical of Mekanism. */
public class MekanismPortEntity extends PartEntity {
    private @Nullable BooleanSupplier outside;

    public MekanismPortEntity(BlockPos pos, BlockState state) {
        super(pos, state);
    }

    @Nullable Tank vapor() {
        return machine() instanceof FluidUser user ? user.fluidOut() : null;
    }

    ServerLevel world() {
        return server();
    }

    @Override
    public void assembled() {
        outside = Mekanism.outside(server(), worldPosition.relative(facing()), facing().getOpposite());
        showLinked(outside.getAsBoolean());
    }

    @Override
    public void detach() {
        super.detach();
        outside = null;
    }

    @Override
    public void serverTick() {
        if (outside != null && machine().age() % 20 == 0) {
            showLinked(outside.getAsBoolean());
        }
    }
}
