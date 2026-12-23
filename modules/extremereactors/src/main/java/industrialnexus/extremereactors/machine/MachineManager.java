package industrialnexus.extremereactors.machine;

import industrialnexus.extremereactors.Kind;
import industrialnexus.extremereactors.PartType;
import industrialnexus.extremereactors.Tier;
import industrialnexus.extremereactors.block.PartBlock;
import industrialnexus.extremereactors.entity.PartEntity;
import it.unimi.dsi.fastutil.longs.LongArrayFIFOQueue;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Finds, builds, ticks and takes apart the machines of one level. */
public final class MachineManager {
    private static final Map<Level, MachineManager> LEVELS = new IdentityHashMap<>();
    /** More connected parts than this cannot be one machine. */
    private static final int MAX_PARTS = 70_000;

    /** A controller that is not in a complete machine, and the blocks its parts are between. */
    private record Loose(BlockPos min, BlockPos max, boolean waitsForChunks) {
        boolean near(BlockPos pos) {
            return pos.getX() >= min.getX() - 1 && pos.getX() <= max.getX() + 1 && pos.getY() >= min.getY() - 1
                    && pos.getY() <= max.getY() + 1 && pos.getZ() >= min.getZ() - 1 && pos.getZ() <= max.getZ() + 1;
        }
    }

    private final ServerLevel level;
    private final List<Machine> machines = new ArrayList<>();
    private final Map<BlockPos, Loose> loose = new LinkedHashMap<>();
    private final Set<BlockPos> dirty = new LinkedHashSet<>();
    /** Machines with changed blocks. */
    private final Set<Machine> damaged = new LinkedHashSet<>();
    private boolean busy;

    private MachineManager(ServerLevel level) {
        this.level = level;
    }

    public static MachineManager get(ServerLevel level) {
        return LEVELS.computeIfAbsent(level, l -> new MachineManager(level));
    }

    public static void onNotify(BlockEvent.NeighborNotifyEvent event) {
        if (event.getLevel() instanceof ServerLevel level) {
            MachineManager manager = LEVELS.get(level);
            if (manager != null && level.getServer().isSameThread()) {
                manager.changed(event.getPos());
            }
        }
    }

    public static void onTick(LevelTickEvent.Post event) {
        if (event.getLevel() instanceof ServerLevel level) {
            MachineManager manager = LEVELS.get(level);
            if (manager != null) {
                manager.tick();
            }
        }
    }

    public static void onUnload(LevelEvent.Unload event) {
        if (event.getLevel() instanceof Level level) {
            LEVELS.remove(level);
        }
    }

    public static void onStopped(ServerStoppedEvent event) {
        LEVELS.clear();
    }

    // --- events ---

    /** Runs something that notifies neighbours without counting as a change of the structure. */
    public void quietly(Runnable task) {
        boolean before = busy;
        busy = true;
        try {
            task.run();
        } finally {
            busy = before;
        }
    }

    private void changed(BlockPos pos) {
        if (busy) {
            return;
        }
        for (Machine machine : machines) {
            if (machine.contains(pos)) {
                damaged.add(machine);
            }
        }
        for (var entry : loose.entrySet()) {
            if (entry.getValue().near(pos)) {
                dirty.add(entry.getKey());
            }
        }
    }

    /** A controller appeared. */
    public void add(BlockPos controller) {
        dirty.add(controller.immutable());
    }

    /** A part goes away for good. */
    public void removed(PartEntity part) {
        Machine machine = part.machine();
        if (machine != null) {
            machine.release(part, true);
            machines.remove(machine);
            damaged.remove(machine);
            quietly(() -> machine.undress(part.getBlockPos()));
            for (PartEntity other : machine.parts) {
                if (other != part && other.type() == PartType.CONTROLLER) {
                    dirty.add(other.getBlockPos());
                }
            }
        }
        forget(part.getBlockPos());
    }

    /** A part leaves with its chunk. */
    public void unloaded(PartEntity part) {
        Machine machine = part.machine();
        if (machine != null) {
            pause(machine);
        }
        forget(part.getBlockPos());
    }

    private void forget(BlockPos pos) {
        loose.remove(pos);
        dirty.remove(pos);
    }

    private void pause(Machine machine) {
        machine.release(null, false);
        machines.remove(machine);
        damaged.remove(machine);
        for (PartEntity part : machine.parts) {
            if (part.type() == PartType.CONTROLLER && !part.isRemoved()) {
                loose.put(part.getBlockPos(), new Loose(machine.min, machine.max, true));
            }
        }
    }

    // --- ticking ---

    private void tick() {
        for (Machine machine : List.copyOf(damaged)) {
            rebuild(machine);
        }
        damaged.clear();
        if (!loose.isEmpty() && level.getGameTime() % 20 == 0) {
            loose.forEach((pos, candidate) -> {
                if (candidate.waitsForChunks) {
                    dirty.add(pos);
                }
            });
        }
        if (!dirty.isEmpty()) {
            List<BlockPos> work = List.copyOf(dirty);
            dirty.clear();
            work.forEach(this::build);
        }
        boolean running = level.tickRateManager().runsNormally();
        for (Machine machine : List.copyOf(machines)) {
            if (!machines.contains(machine)) {
                continue;
            }
            if (!machine.loaded()) {
                pause(machine);
            } else if (running) {
                machine.serverTick();
            }
        }
    }

    private void rebuild(Machine machine) {
        if (!machines.contains(machine)) {
            return;
        }
        if (!machine.loaded()) {
            pause(machine);
            return;
        }
        BlockPos controller = machine.master.getBlockPos();
        Object result = find(controller);
        if (result instanceof Machine same && same.min.equals(machine.min) && same.max.equals(machine.max) && same.tier == machine.tier) {
            machine.release(null, false);
            machines.remove(machine);
            start(same);
            return;
        }
        machine.release(null, true);
        machines.remove(machine);
        quietly(() -> machine.undress(null));
        for (PartEntity part : machine.parts) {
            if (part.type() == PartType.CONTROLLER && !part.isRemoved()) {
                dirty.add(part.getBlockPos());
            }
        }
    }

    private void start(Machine machine) {
        machines.add(machine);
        quietly(machine::assemble);
        for (PartEntity part : machine.parts) {
            forget(part.getBlockPos());
        }
    }

    private void build(BlockPos controller) {
        if (!level.isLoaded(controller)) {
            forget(controller);
            return;
        }
        if (!(level.getBlockEntity(controller) instanceof PartEntity entity) || entity.type() != PartType.CONTROLLER) {
            forget(controller);
            return;
        }
        if (entity.machine() != null) {
            return;
        }
        if (find(controller) instanceof Machine machine) {
            // Blocks of a machine that is still running may have been joined to these.
            for (Machine other : new HashMap<>(owners(machine)).keySet()) {
                other.release(null, true);
                machines.remove(other);
            }
            start(machine);
        }
    }

    private Map<Machine, Boolean> owners(Machine machine) {
        Map<Machine, Boolean> owners = new IdentityHashMap<>();
        for (PartEntity part : machine.parts) {
            if (part.machine() != null) {
                owners.put(part.machine(), true);
            }
        }
        return owners;
    }

    // --- finding machines ---

    /** @return a {@link Machine} that can be started, a {@link Problem}, or null when chunks are missing */
    private @Nullable Object find(BlockPos start) {
        if (!(level.getBlockState(start).getBlock() instanceof PartBlock first)) {
            return null;
        }
        Kind kind = first.part.kind();
        Tier tier = first.part.tier();
        int minX = start.getX(), minY = start.getY(), minZ = start.getZ(), maxX = minX, maxY = minY, maxZ = minZ;
        LongOpenHashSet seen = new LongOpenHashSet();
        LongArrayFIFOQueue queue = new LongArrayFIFOQueue();
        seen.add(start.asLong());
        queue.enqueue(start.asLong());
        boolean missing = false;
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        while (!queue.isEmpty() && seen.size() < MAX_PARTS) {
            long at = queue.dequeueLong();
            for (Direction side : Direction.values()) {
                long next = BlockPos.offset(at, side);
                if (seen.contains(next)) {
                    continue;
                }
                pos.set(next);
                if (!level.isLoaded(pos)) {
                    missing |= !level.isOutsideBuildHeight(pos);
                    continue;
                }
                if (level.getBlockState(pos).getBlock() instanceof PartBlock part && part.part.kind() == kind) {
                    seen.add(next);
                    queue.enqueue(next);
                    minX = Math.min(minX, pos.getX());
                    minY = Math.min(minY, pos.getY());
                    minZ = Math.min(minZ, pos.getZ());
                    maxX = Math.max(maxX, pos.getX());
                    maxY = Math.max(maxY, pos.getY());
                    maxZ = Math.max(maxZ, pos.getZ());
                }
            }
        }
        BlockPos min = new BlockPos(minX, minY, minZ), max = new BlockPos(maxX, maxY, maxZ);
        // Parts at the edge of the loaded area are not a problem as long as the machine is complete without what is behind it.
        Object result;
        Machine machine = kind.factory.get();
        try {
            machine.scan(level, kind, tier, min, max);
            return machine;
        } catch (Problem problem) {
            result = missing ? null : problem;
        }
        if (first.part.type() == PartType.CONTROLLER) {
            loose.put(start, new Loose(min, max, missing));
        }
        return result;
    }

    /** Why the blocks around a part do not make a machine; null when they do or when it is not known yet. */
    public @Nullable Problem diagnose(BlockPos pos) {
        return find(pos.immutable()) instanceof Problem problem ? problem : null;
    }

    public @Nullable Machine machineAt(BlockPos pos) {
        for (Machine machine : machines) {
            if (machine.contains(pos)) {
                return machine;
            }
        }
        return null;
    }
}
