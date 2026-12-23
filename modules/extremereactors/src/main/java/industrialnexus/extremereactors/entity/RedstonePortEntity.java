package industrialnexus.extremereactors.entity;

import net.minecraft.core.HolderLookup;
import industrialnexus.extremereactors.Config;
import industrialnexus.extremereactors.block.DeviceBlock;
import industrialnexus.extremereactors.machine.MachineManager;
import industrialnexus.extremereactors.machine.Reactor;
import industrialnexus.extremereactors.machine.Turbine;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/** Controls a machine by redstone, or gives a signal that depends on the machine. */
public class RedstonePortEntity extends PartEntity {
    private @Nullable Sensor sensor;
    private @Nullable Sensor.Behavior behavior;
    private int value1;
    private int value2;
    private int lastSignal = -1;

    public RedstonePortEntity(BlockPos pos, BlockState state) {
        super(pos, state);
    }

    public boolean givesSignal() {
        return sensor != null && sensor.isOutput();
    }

    @Override
    public void assembled() {
        lastSignal = -1;
        update();
    }

    @Override
    public void neighborChanged() {
        if (machine() != null && !givesSignal()) {
            readSignal();
        }
    }

    @Override
    public void serverTick() {
        if (givesSignal() && machine().age() % Config.REDSTONE_TICKS.get() == 0) {
            giveSignal();
        }
    }

    /** Applies new settings at once. */
    private void update() {
        if (machine() == null) {
            return;
        }
        if (givesSignal()) {
            giveSignal();
        } else {
            light(false);
            lastSignal = -1;
            readSignal();
        }
    }

    private void light(boolean lit) {
        if (getBlockState().getValue(DeviceBlock.LIT) != lit) {
            show(getBlockState().setValue(DeviceBlock.LIT, lit));
            MachineManager.get(server()).quietly(() -> server().updateNeighborsAt(worldPosition, getBlockState().getBlock()));
        }
    }

    private void giveSignal() {
        double now = sensor.read(machine());
        light(switch (behavior) {
            case WHILE_ABOVE -> now > value1;
            case WHILE_BELOW -> now < value1;
            case WHILE_BETWEEN -> now >= Math.min(value1, value2) && now <= Math.max(value1, value2);
            default -> false;
        });
    }

    private void readSignal() {
        int signal = server().getSignal(worldPosition.relative(facing()), facing());
        int before = lastSignal;
        lastSignal = signal;
        if (sensor == null || signal == before) {
            return;
        }
        boolean on = signal > 0;
        boolean pulse = on && before == 0;
        light(on);
        switch (sensor) {
            case REACTOR_ACTIVE, TURBINE_ACTIVE -> toggle(on, pulse, machine().active(), machine()::setActive);
            case TURBINE_COILS -> {
                Turbine turbine = (Turbine) machine();
                toggle(on, pulse, turbine.engaged(), turbine::setEngaged);
            }
            case REACTOR_EJECT_WASTE -> {
                if (pulse) {
                    ((Reactor) machine()).eject(false, null, false);
                }
            }
            case REACTOR_CONTROL_ROD -> {
                Reactor reactor = (Reactor) machine();
                switch (behavior) {
                    case SET_FROM_SIGNAL -> reactor.setInsertion(on ? value1 : value2);
                    case SET_FROM_LEVEL -> reactor.setInsertion(signal * 100 / 15);
                    case SET_ON_PULSE -> {
                        if (pulse) {
                            reactor.setInsertion(value1);
                        }
                    }
                    case AUGMENT_ON_PULSE, REDUCE_ON_PULSE -> {
                        if (pulse) {
                            reactor.addInsertion(behavior == Sensor.Behavior.AUGMENT_ON_PULSE ? value1 : -value1);
                        }
                    }
                    default -> {
                    }
                }
            }
            case TURBINE_FLOW -> {
                Turbine turbine = (Turbine) machine();
                int max = turbine.tier().maxFlow;
                switch (behavior) {
                    case SET_FROM_SIGNAL -> turbine.setFlow(on ? value1 : value2);
                    case SET_FROM_LEVEL -> turbine.setFlow(signal * max / 15);
                    case SET_ON_PULSE -> {
                        if (pulse) {
                            turbine.setFlow(value1);
                        }
                    }
                    case AUGMENT_ON_PULSE, REDUCE_ON_PULSE -> {
                        if (pulse) {
                            turbine.setFlow(turbine.flow() + (behavior == Sensor.Behavior.AUGMENT_ON_PULSE ? value1 : -value1));
                        }
                    }
                    default -> {
                    }
                }
            }
            default -> {
            }
        }
    }

    private void toggle(boolean on, boolean pulse, boolean current, java.util.function.Consumer<Boolean> target) {
        if (behavior == Sensor.Behavior.SET_FROM_SIGNAL) {
            target.accept(on);
        } else if (pulse) {
            target.accept(!current);
        }
    }

    @Override
    public boolean hasMenu() {
        return true;
    }

    @Override
    public void gui(CompoundTag tag) {
        tag.putInt("sensor", sensor == null ? -1 : sensor.ordinal());
        tag.putInt("behavior", behavior == null ? -1 : behavior.ordinal());
        tag.putInt("value1", value1);
        tag.putInt("value2", value2);
    }

    @Override
    public void action(ServerPlayer player, String action, int value, String text) {
        switch (action) {
            case "sensor" -> {
                Sensor chosen = value >= 0 && value < Sensor.values().length ? Sensor.values()[value] : null;
                sensor = chosen != null && chosen.kind == part.kind() ? chosen : null;
                behavior = sensor == null ? null : sensor.behaviors.getFirst();
                value1 = value2 = 0;
            }
            case "behavior" -> {
                if (sensor != null && value >= 0 && value < Sensor.Behavior.values().length
                        && sensor.behaviors.contains(Sensor.Behavior.values()[value])) {
                    behavior = Sensor.Behavior.values()[value];
                }
            }
            case "value1" -> value1 = Math.max(0, value);
            case "value2" -> value2 = Math.max(0, value);
            default -> {
                return;
            }
        }
        save();
        update();
    }

    @Override
    protected void saveAdditional(CompoundTag output, HolderLookup.Provider registries) {
        super.saveAdditional(output, registries);
        output.putString("sensor", sensor == null ? "" : sensor.name());
        output.putString("behavior", behavior == null ? "" : behavior.name());
        output.putInt("value1", value1);
        output.putInt("value2", value2);
    }

    @Override
    protected void loadAdditional(CompoundTag input, HolderLookup.Provider registries) {
        super.loadAdditional(input, registries);
        String name = input.getString("sensor");
        sensor = Sensor.of(part.kind()).stream().filter(s -> s.name().equals(name)).findFirst().orElse(null);
        String mode = input.getString("behavior");
        behavior = sensor == null ? null : sensor.behaviors.stream().filter(b -> b.name().equals(mode)).findFirst().orElse(sensor.behaviors.getFirst());
        value1 = input.getInt("value1");
        value2 = input.getInt("value2");
    }
}
