package industrialnexus.extremereactors.machine;

import industrialnexus.extremereactors.Kind;
import industrialnexus.extremereactors.PartType;
import industrialnexus.extremereactors.Tier;
import industrialnexus.extremereactors.block.DeviceBlock;
import industrialnexus.extremereactors.block.PartBlock;
import industrialnexus.extremereactors.entity.PartEntity;
import industrialnexus.extremereactors.entity.PowerPortEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

/** A complete multiblock machine. It exists only on the server and only while all of its blocks are in place and loaded. */
public abstract class Machine {
    /** Changes the look of a block without telling its neighbours. */
    static final int QUIET = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;

    protected ServerLevel level;
    protected Kind kind;
    protected Tier tier;
    protected BlockPos min;
    protected BlockPos max;
    protected int partCount;
    protected boolean hasGlass;
    protected final List<PartEntity> parts = new ArrayList<>();
    /** The part that saves the contents of the machine. */
    protected PartEntity master;
    protected boolean active;
    protected int age;
    private boolean alive;

    // --- checking the structure ---

    /** Fills this machine with the blocks between two corners, or tells what is wrong with them. */
    final void scan(ServerLevel level, Kind kind, Tier tier, BlockPos min, BlockPos max) throws Problem {
        this.level = level;
        this.kind = kind;
        this.tier = tier;
        this.min = min;
        this.max = max;
        checkSize();
        String key = "multiblock.validation." + kind.id;
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int y = min.getY(); y <= max.getY(); y++) {
            for (int z = min.getZ(); z <= max.getZ(); z++) {
                for (int x = min.getX(); x <= max.getX(); x++) {
                    pos.set(x, y, z);
                    BlockState state = level.getBlockState(pos);
                    int sides = outward(pos).size();
                    PartBlock part = state.getBlock() instanceof PartBlock p && p.part.kind() == kind ? p : null;
                    if (sides == 0) {
                        if (part != null && part.part.type().place != PartType.Place.INSIDE) {
                            throw new Problem(pos.immutable(), key + ".invalid_part_for_interior");
                        }
                        checkInside(pos.immutable(), state, part);
                    } else {
                        if (part == null) {
                            throw new Problem(pos.immutable(), exteriorKey(), Problem.name(state.getBlock()));
                        }
                        if (sides > 1 && part.part.type() != PartType.CASING) {
                            throw new Problem(pos.immutable(), key + ".invalid_frame_block");
                        }
                        if (part.part.type().place == PartType.Place.INSIDE) {
                            throw new Problem(pos.immutable(), exteriorKey(), Problem.name(part));
                        }
                        hasGlass |= part.part.type() == PartType.GLASS;
                    }
                    if (part != null) {
                        partCount++;
                        if (part.part.tier() != tier) {
                            throw new Problem(pos.immutable(), "gui.bigreactors.rewrite.mixed_tiers");
                        }
                        if (level.getBlockEntity(pos) instanceof PartEntity entity) {
                            parts.add(entity);
                        }
                    }
                }
            }
        }
        for (PartEntity entity : parts) {
            if (master == null && entity.type() == PartType.CONTROLLER) {
                master = entity;
            }
        }
        checkWhole();
    }

    private String exteriorKey() {
        return "multiblock.validation." + kind.id + (kind == Kind.REPROCESSOR || kind == Kind.FLUIDIZER ? ".invalid_block" : ".invalid_block_for_exterior");
    }

    private void checkSize() throws Problem {
        int x = width(Direction.Axis.X), y = width(Direction.Axis.Y), z = width(Direction.Axis.Z);
        int side = maxSide(), height = maxHeight();
        if (x < 3 || y < 3 || z < 3) {
            throw new Problem(null, "gui.bigreactors.rewrite.too_small", 3, 3, 3);
        }
        if (x > side || z > side || y > height) {
            throw new Problem(null, "gui.bigreactors.rewrite.too_big", side, height, side);
        }
    }

    protected abstract int maxSide();

    protected abstract int maxHeight();

    /** @param part the block when it is a part of this kind of machine */
    protected abstract void checkInside(BlockPos pos, BlockState state, @Nullable PartBlock part) throws Problem;

    /** Called when all blocks are known to be allowed where they are. */
    protected abstract void checkWhole() throws Problem;

    protected int width(Direction.Axis axis) {
        return max.get(axis) - min.get(axis) + 1;
    }

    /** The sides of the hull that a position is on; empty for the inside. */
    public EnumSet<Direction> outward(BlockPos pos) {
        EnumSet<Direction> sides = EnumSet.noneOf(Direction.class);
        for (Direction side : Direction.values()) {
            Direction.Axis axis = side.getAxis();
            if (pos.get(axis) == (side.getAxisDirection() == Direction.AxisDirection.POSITIVE ? max : min).get(axis)) {
                sides.add(side);
            }
        }
        return sides;
    }

    public boolean contains(BlockPos pos) {
        return pos.getX() >= min.getX() && pos.getX() <= max.getX() && pos.getY() >= min.getY() && pos.getY() <= max.getY()
                && pos.getZ() >= min.getZ() && pos.getZ() <= max.getZ();
    }

    protected Iterable<BlockPos> inside() {
        return BlockPos.betweenClosed(min.offset(1, 1, 1), max.offset(-1, -1, -1));
    }

    protected int volume() {
        return (width(Direction.Axis.X) - 2) * (width(Direction.Axis.Y) - 2) * (width(Direction.Axis.Z) - 2);
    }

    protected int outerVolume() {
        return width(Direction.Axis.X) * width(Direction.Axis.Y) * width(Direction.Axis.Z);
    }

    protected int count(PartType... types) {
        List<PartType> wanted = List.of(types);
        return (int) parts.stream().filter(p -> wanted.contains(p.type())).count();
    }

    protected List<PartEntity> parts(PartType... types) {
        List<PartType> wanted = List.of(types);
        return parts.stream().filter(p -> wanted.contains(p.type())).toList();
    }

    protected String key(String name) {
        return "multiblock.validation." + kind.id + "." + name;
    }

    // --- life ---

    final void assemble() {
        alive = true;
        CompoundTag data = null;
        for (PartEntity part : parts) {
            part.attach(this);
            if (part.contents != null && data == null) {
                data = part.contents;
                part.contents = null;
            }
        }
        prepare();
        if (data != null) {
            ValueInput input = TagValueInput.create(ProblemReporter.DISCARDING, level.registryAccess(), data);
            active = input.getBooleanOr("active", false);
            load(input);
        }
        for (BlockPos pos : BlockPos.betweenClosed(min, max)) {
            BlockState state = level.getBlockState(pos);
            if (state.getBlock() instanceof PartBlock part) {
                change(pos.immutable(), state, dress(pos, part.assembled(state, outward(pos))));
            }
        }
        started();
        showActive();
        for (PartEntity part : parts) {
            part.assembled();
            level.invalidateCapabilities(part.getBlockPos());
        }
        level.blockEntityChanged(master.getBlockPos());
    }

    /** The machine-specific look of a block. */
    protected BlockState dress(BlockPos pos, BlockState state) {
        return state;
    }

    protected void change(BlockPos pos, BlockState from, BlockState to) {
        if (from != to) {
            level.setBlock(pos, to, QUIET);
        }
    }

    /** Sets sizes and capacities; the contents are not loaded yet. */
    protected abstract void prepare();

    /** Called when the contents are loaded and all blocks look right. */
    protected void started() {
    }

    /** The contents for the master part to save. */
    public final CompoundTag contents() {
        TagValueOutput output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, level.registryAccess());
        output.putBoolean("active", active);
        save(output);
        return output.buildResult();
    }

    protected abstract void save(ValueOutput output);

    protected abstract void load(ValueInput input);

    /** Loads a tank, whose size may have changed since. */
    protected static void loadTank(ValueInput input, String key, Tank tank) {
        int capacity = tank.capacity();
        input.child(key).ifPresent(tank::deserialize);
        tank.setCapacity(capacity);
    }

    /**
     * Takes the machine apart. The contents go to the master part, or to another part when that one is being removed.
     *
     * @param removed a part that is about to be removed
     */
    final void release(@Nullable PartEntity removed, boolean broken) {
        if (!alive) {
            return;
        }
        alive = false;
        if (broken) {
            broken();
        }
        PartEntity keeper = master;
        if (keeper == removed || keeper.isRemoved()) {
            keeper = parts.stream().filter(p -> p != removed && !p.isRemoved()).findFirst().orElse(null);
        }
        if (keeper != null) {
            keeper.contents = contents();
            level.blockEntityChanged(keeper.getBlockPos());
        }
        for (PartEntity part : parts) {
            part.detach();
            if (part != removed) {
                level.invalidateCapabilities(part.getBlockPos());
            }
        }
    }

    /** Called when blocks went missing, but not when chunks are unloaded. */
    protected void broken() {
    }

    /** Gives all blocks the look they have outside a machine. */
    final void undress(@Nullable BlockPos except) {
        for (BlockPos pos : BlockPos.betweenClosed(min, max)) {
            if (!pos.equals(except)) {
                BlockState state = level.getBlockState(pos);
                if (state.getBlock() instanceof PartBlock part && part.part.kind() == kind) {
                    change(pos.immutable(), state, part.loose(state));
                }
            }
        }
    }

    final boolean loaded() {
        for (int x = SectionPos.blockToSectionCoord(min.getX()); x <= SectionPos.blockToSectionCoord(max.getX()); x++) {
            for (int z = SectionPos.blockToSectionCoord(min.getZ()); z <= SectionPos.blockToSectionCoord(max.getZ()); z++) {
                if (!level.hasChunk(x, z)) {
                    return false;
                }
            }
        }
        return true;
    }

    final void serverTick() {
        age++;
        tick();
        for (PartEntity part : parts) {
            part.serverTick();
        }
        if (age % 20 == 0) {
            level.blockEntityChanged(master.getBlockPos());
        }
    }

    protected abstract void tick();

    // --- use by the parts ---

    public Kind kind() {
        return kind;
    }

    public Tier tier() {
        return tier;
    }

    public ServerLevel level() {
        return level;
    }

    public PartEntity master() {
        return master;
    }

    public BlockPos min() {
        return min;
    }

    public BlockPos max() {
        return max;
    }

    public boolean active() {
        return active;
    }

    public int age() {
        return age;
    }

    public void setActive(boolean active) {
        if (this.active != active) {
            this.active = active;
            showActive();
            level.blockEntityChanged(master.getBlockPos());
        }
    }

    private void showActive() {
        for (PartEntity part : parts(PartType.CONTROLLER)) {
            BlockState state = level.getBlockState(part.getBlockPos());
            if (state.hasProperty(DeviceBlock.ACTIVE)) {
                change(part.getBlockPos(), state, state.setValue(DeviceBlock.ACTIVE, active));
            }
        }
    }

    /** What the controller shows. */
    public abstract void gui(CompoundTag tag);

    /** A button on the controller. */
    public void action(ServerPlayer player, String action, int value) {
        if (action.equals("active")) {
            setActive(value != 0);
        }
    }

    public @Nullable EnergyStore energy() {
        return null;
    }

    /** FE per tick a charging port gives to an item. */
    public int chargeRate() {
        return 0;
    }

    /** Shares energy equally over the ports that push it out. */
    protected void distributeEnergy(EnergyStore energy, List<? extends PowerPortEntity> ports) {
        var linked = ports.stream().filter(PowerPortEntity::pushes).toList();
        if (!linked.isEmpty() && energy.amount() > 0) {
            long share = Math.max(1, energy.amount() / linked.size());
            for (var port : linked) {
                port.push(energy, share);
            }
        }
    }
}
