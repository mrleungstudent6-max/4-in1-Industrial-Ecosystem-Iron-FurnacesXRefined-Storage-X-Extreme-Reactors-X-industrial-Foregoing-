package industrialnexus.extremereactors.entity;

import industrialnexus.storage.Nbt;
import industrialnexus.extremereactors.machine.Reactor;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.state.BlockState;
import industrialnexus.storage.ValueInput;
import industrialnexus.storage.ValueOutput;
import net.minecraft.world.phys.AABB;

/** Slows down the fuel rods behind it. On the client it also draws their contents. */
public class ControlRodEntity extends PartEntity {
    private String name = "";
    /** Percent. */
    private int insertion;

    public ControlRodEntity(BlockPos pos, BlockState state) {
        super(pos, state);
    }

    public String name() {
        return name;
    }

    public void setName(String text) {
        name = net.minecraft.util.StringUtil.filterText(text.substring(0, Math.min(32, text.length())));
        save();
    }

    public int insertion() {
        return insertion;
    }

    public void setInsertion(int insertion) {
        this.insertion = Math.clamp(insertion, 0, 100);
        save();
    }

    @Override
    public boolean hasMenu() {
        return true;
    }

    @Override
    public void gui(CompoundTag tag) {
        tag.putString("name", name);
        tag.putInt("insertion", insertion);
    }

    @Override
    public void action(ServerPlayer player, String action, int value, String text) {
        switch (action) {
            case "insertion" -> setInsertion(value);
            case "insertion_all" -> {
                if (machine() instanceof Reactor reactor) {
                    reactor.setInsertion(value);
                }
            }
            case "name" -> setName(text);
            default -> {
            }
        }
    }

    /** The space the fuel rods take up, for drawing. */
    public AABB column() {
        int length = Nbt.getIntOr(shown, "length", 0);
        return new AABB(worldPosition).minmax(new AABB(worldPosition.relative(facing().getOpposite(), length)));
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putString("name", name);
        output.putInt("insertion", insertion);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        name = input.getStringOr("name", "");
        insertion = Math.clamp(input.getIntOr("insertion", 0), 0, 100);
    }
}
