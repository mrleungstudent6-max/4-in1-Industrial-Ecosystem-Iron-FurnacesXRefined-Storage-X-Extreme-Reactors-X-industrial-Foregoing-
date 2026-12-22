package industrialnexus.extremereactors.entity;

import industrialnexus.extremereactors.Content;
import industrialnexus.extremereactors.PartType;
import industrialnexus.extremereactors.machine.FluidUser;
import industrialnexus.extremereactors.machine.Reactor;
import industrialnexus.extremereactors.machine.Turbine;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;

/** Parts without settings: the rotor bearing, the collector and the creative sources of water and steam. */
public class SimpleEntity extends PartEntity {
    public SimpleEntity(BlockPos pos, BlockState state) {
        super(pos, state);
    }

    @Override
    public void serverTick() {
        if (type() == PartType.CREATIVE_SOURCE && machine() instanceof FluidUser user) {
            if (machine() instanceof Reactor && machine().active()) {
                user.fluidIn().produce(Fluids.WATER, 1000);
            } else if (machine() instanceof Turbine turbine) {
                user.fluidIn().produce(Content.STEAM.source().get(), turbine.tier().maxFlow);
            }
        }
    }
}
