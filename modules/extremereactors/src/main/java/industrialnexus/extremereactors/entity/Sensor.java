package industrialnexus.extremereactors.entity;

import industrialnexus.extremereactors.Kind;
import industrialnexus.extremereactors.machine.EnergyStore;
import industrialnexus.extremereactors.machine.FluidUser;
import industrialnexus.extremereactors.machine.Machine;
import industrialnexus.extremereactors.machine.Reactor;
import industrialnexus.extremereactors.machine.Turbine;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.function.ToDoubleFunction;

/** What a redstone port does with the machine, or tells about it. */
public enum Sensor {
    REACTOR_ACTIVE(Kind.REACTOR, "inputactive", Behavior.SWITCH, null),
    REACTOR_CONTROL_ROD(Kind.REACTOR, "inputsetcontrolrod", Behavior.VALUE, null),
    REACTOR_EJECT_WASTE(Kind.REACTOR, "inputejectwaste", List.of(Behavior.PERFORM_ON_PULSE), null),
    REACTOR_FUEL_HEAT(Kind.REACTOR, "outputfueltemperature", Behavior.OUTPUT, m -> ((Reactor) m).fuelHeat()),
    REACTOR_CASING_HEAT(Kind.REACTOR, "outputcasingtemperature", Behavior.OUTPUT, m -> ((Reactor) m).reactorHeat()),
    REACTOR_RICHNESS(Kind.REACTOR, "outputfuelrichness", Behavior.OUTPUT, m -> ((Reactor) m).richness() * 100),
    REACTOR_FUEL(Kind.REACTOR, "outputfuelamount", Behavior.OUTPUT, m -> ((Reactor) m).fuel()),
    REACTOR_WASTE(Kind.REACTOR, "outputwasteamount", Behavior.OUTPUT, m -> ((Reactor) m).waste()),
    REACTOR_ENERGY(Kind.REACTOR, "outputenergyamount", Behavior.OUTPUT, Sensor::energy),
    REACTOR_COOLANT(Kind.REACTOR, "outputcoolantamount", Behavior.OUTPUT, m -> ((FluidUser) m).fluidIn().amount()),
    REACTOR_VAPOR(Kind.REACTOR, "outputvaporamount", Behavior.OUTPUT, m -> ((FluidUser) m).fluidOut().amount()),
    TURBINE_ACTIVE(Kind.TURBINE, "inputactive", Behavior.SWITCH, null),
    TURBINE_COILS(Kind.TURBINE, "inputengagecoils", Behavior.SWITCH, null),
    TURBINE_FLOW(Kind.TURBINE, "inputflowregulator", Behavior.VALUE, null),
    TURBINE_RPM(Kind.TURBINE, "outputrotorspeed", Behavior.OUTPUT, m -> ((Turbine) m).rpm()),
    TURBINE_ENERGY(Kind.TURBINE, "outputenergyamount", Behavior.OUTPUT, Sensor::energy),
    TURBINE_COOLANT(Kind.TURBINE, "outputcoolantamount", Behavior.OUTPUT, m -> ((FluidUser) m).fluidOut().amount()),
    TURBINE_VAPOR(Kind.TURBINE, "outputvaporamount", Behavior.OUTPUT, m -> ((FluidUser) m).fluidIn().amount());

    public enum Behavior {
        SET_FROM_SIGNAL, TOGGLE_ON_PULSE, SET_FROM_LEVEL, SET_ON_PULSE, AUGMENT_ON_PULSE, REDUCE_ON_PULSE, PERFORM_ON_PULSE,
        WHILE_ABOVE, WHILE_BELOW, WHILE_BETWEEN;

        static final List<Behavior> SWITCH = List.of(SET_FROM_SIGNAL, TOGGLE_ON_PULSE);
        static final List<Behavior> VALUE = List.of(SET_FROM_SIGNAL, SET_FROM_LEVEL, SET_ON_PULSE, AUGMENT_ON_PULSE, REDUCE_ON_PULSE);
        static final List<Behavior> OUTPUT = List.of(WHILE_ABOVE, WHILE_BELOW, WHILE_BETWEEN);

        public String key() {
            return "gui.bigreactors.rewrite.behavior." + name().toLowerCase(Locale.ROOT);
        }
    }

    public final Kind kind;
    public final String id;
    public final List<Behavior> behaviors;
    private final ToDoubleFunction<Machine> value;

    Sensor(Kind kind, String id, List<Behavior> behaviors, ToDoubleFunction<Machine> value) {
        this.kind = kind;
        this.id = id;
        this.behaviors = behaviors;
        this.value = value;
    }

    private static double energy(Machine machine) {
        EnergyStore energy = machine.energy();
        return energy == null ? 0 : energy.fill() * 100;
    }

    public String key() {
        return "gui.bigreactors." + kind.id + ".redstoneport.sensortype." + id;
    }

    public boolean isOutput() {
        return value != null;
    }

    public double read(Machine machine) {
        return value.applyAsDouble(machine);
    }

    /** How many numbers the player has to give for a behaviour. */
    public int numbers(Behavior behavior) {
        return switch (behavior) {
            case WHILE_BETWEEN -> 2;
            case WHILE_ABOVE, WHILE_BELOW, SET_ON_PULSE, AUGMENT_ON_PULSE, REDUCE_ON_PULSE -> 1;
            case SET_FROM_SIGNAL -> behaviors == Behavior.VALUE ? 2 : 0;
            default -> 0;
        };
    }

    public static List<Sensor> of(Kind kind) {
        return Arrays.stream(values()).filter(s -> s.kind == kind).toList();
    }
}
