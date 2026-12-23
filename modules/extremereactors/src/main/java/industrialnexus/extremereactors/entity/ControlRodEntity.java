package industrialnexus.extremereactors.entity;

import net.minecraft.core.HolderLookup;
import industrialnexus.extremereactors.machine.Reactor;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.state.BlockState;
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
        int length = shown.getInt("length");
        return new AABB(worldPosition).minmax(new AABB(worldPosition.relative(facing().getOpposite(), length)));
    }

    @Override
    protected void saveAdditional(CompoundTag output, HolderLookup.Provider registries) {
        super.saveAdditional(output, registries);
        output.putString("name", name);
        output.putInt("insertion", insertion);
    }

    @Override
    protected void loadAdditional(CompoundTag input, HolderLookup.Provider registries) {
        super.loadAdditional(input, registries);
        name = input.getString("name");
        insertion = Math.clamp(input.getInt("insertion"), 0, 100);
    }
}
