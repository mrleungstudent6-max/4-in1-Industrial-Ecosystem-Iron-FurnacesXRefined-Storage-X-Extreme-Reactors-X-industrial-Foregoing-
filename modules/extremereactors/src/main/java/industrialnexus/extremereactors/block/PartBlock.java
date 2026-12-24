package industrialnexus.extremereactors.block;

import com.mojang.serialization.MapCodec;
import industrialnexus.extremereactors.Part;
import industrialnexus.extremereactors.machine.Machine;
import industrialnexus.extremereactors.machine.MachineManager;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jspecify.annotations.Nullable;

import java.util.EnumSet;

/** Any block that is a part of a multiblock machine. */
public abstract class PartBlock extends Block {
    public final Part part;

    protected PartBlock(Part part, Properties properties) {
        super(properties);
        this.part = part;
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        throw new UnsupportedOperationException("Part blocks have no codec");
    }

    /** The state to show while the block is in a complete machine; {@code outward} holds the sides of the hull it is on. */
    public BlockState assembled(BlockState state, EnumSet<Direction> outward) {
        return state;
    }

    public BlockState loose(BlockState state) {
        return state;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        // An empty hand tells what keeps the machine from being complete.
        if (player.isSecondaryUseActive() || !player.getMainHandItem().isEmpty()) {
            return InteractionResult.PASS;
        }
        if (level instanceof ServerLevel server) {
            Machine machine = MachineManager.get(server).machineAt(pos);
            if (machine != null) {
                return InteractionResult.PASS;
            }
            tellProblem(server, pos, player);
        }
        return InteractionResult.SUCCESS;
    }

    protected static void tellProblem(ServerLevel level, BlockPos pos, Player player) {
        var problem = MachineManager.get(level).diagnose(pos);
        if (problem != null) {
            player.displayClientMessage(problem.message().copy().withStyle(ChatFormatting.YELLOW), false);
        }
    }

    protected static @Nullable Machine machine(Level level, BlockPos pos) {
        return level instanceof ServerLevel server ? MachineManager.get(server).machineAt(pos) : null;
    }
}
