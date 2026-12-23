package industrialnexus.extremereactors.computer;

import dan200.computercraft.api.lua.IArguments;
import dan200.computercraft.api.lua.ILuaContext;
import dan200.computercraft.api.lua.LuaException;
import dan200.computercraft.api.lua.MethodResult;
import dan200.computercraft.api.peripheral.IComputerAccess;
import dan200.computercraft.api.peripheral.IDynamicPeripheral;
import dan200.computercraft.api.peripheral.IPeripheral;
import industrialnexus.extremereactors.entity.PartEntity;
import industrialnexus.extremereactors.machine.Energizer;
import industrialnexus.extremereactors.machine.Machine;
import industrialnexus.extremereactors.machine.Reactor;
import industrialnexus.extremereactors.machine.Turbine;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import org.jetbrains.annotations.Nullable;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;

/** What a computer can do with a machine. The names of the methods are those of Extreme Reactors 2 and Big Reactors. */
final class MachinePeripheral implements IDynamicPeripheral {
    /** Runs on the thread of the computer when it only looks at the machine, and on that of the server when it changes it. */
    @FunctionalInterface
    interface Method<M extends Machine> {
        @Nullable Object call(M machine, IArguments arguments) throws LuaException;
    }

    /** The methods of one kind of machine, in a fixed order. */
    static final class Methods<M extends Machine> {
        private record Entry<M extends Machine>(Method<M> method, boolean changes) {
        }

        private final Class<M> machine;
        private final Map<String, Entry<M>> methods = new LinkedHashMap<>();
        private final String[] names;
        private final Entry<M>[] entries;

        @SuppressWarnings("unchecked")
        Methods(Class<M> machine, java.util.function.Consumer<Methods<M>> content) {
            this.machine = machine;
            get("getActive", Machine::active);
            set("setActive", (m, arguments) -> m.setActive(arguments.getBoolean(0)));
            get("getEnergyStored", m -> (double) m.energy().amount());
            get("getEnergyStoredAsText", m -> text(m.energy().amount()));
            get("getEnergyCapacity", m -> (double) m.energy().capacity());
            content.accept(this);
            names = methods.keySet().toArray(String[]::new);
            entries = methods.values().toArray(Entry[]::new);
        }

        void get(String name, Function<M, @Nullable Object> getter) {
            find(name, (m, arguments) -> getter.apply(m));
        }

        /** A getter for something the screen of the machine shows as well. */
        void shown(String name, Function<CompoundTag, @Nullable Object> getter) {
            get(name, m -> getter.apply(shownBy(m)));
        }

        void find(String name, Method<M> method) {
            methods.put(name, new Entry<>(method, false));
        }

        void set(String name, Action<M> action) {
            methods.put(name, new Entry<>((m, arguments) -> {
                action.run(m, arguments);
                return null;
            }, true));
        }
    }

    @FunctionalInterface
    interface Action<M extends Machine> {
        void run(M machine, IArguments arguments) throws LuaException;
    }

    /** These work even when the machine is not complete. */
    private static final String[] ALWAYS = {"getConnected", "mbIsConnected", "mbIsAssembled",
            "getMinimumCoordinate", "getMaximumCoordinate", "mbGetMinimumCoordinate", "mbGetMaximumCoordinate"};

    private final PartEntity port;
    private final Methods<?> methods;
    private final String type;

    MachinePeripheral(PartEntity port) {
        this.port = port;
        switch (port.part.kind()) {
            case REACTOR -> {
                type = "BigReactors-Reactor";
                methods = ReactorMethods.ALL;
            }
            case TURBINE -> {
                type = "BigReactors-Turbine";
                methods = TurbineMethods.ALL;
            }
            default -> {
                type = "BigReactors-Energizer";
                methods = EnergizerMethods.ALL;
            }
        }
    }

    static CompoundTag shownBy(Machine machine) {
        CompoundTag tag = new CompoundTag();
        machine.gui(tag);
        return tag;
    }

    static String text(double amount) {
        String[] units = {"", "k", "M", "G", "T", "P", "E"};
        int unit = 0;
        while (Math.abs(amount) >= 1000 && unit < units.length - 1) {
            amount /= 1000;
            unit++;
        }
        return String.format(Locale.ROOT, "%.2f %sFE", amount, units[unit]);
    }

    @Override
    public String getType() {
        return type;
    }

    @Override
    public Object getTarget() {
        return port;
    }

    @Override
    public boolean equals(@Nullable IPeripheral other) {
        return other instanceof MachinePeripheral peripheral && peripheral.port == port;
    }

    @Override
    public String[] getMethodNames() {
        String[] names = java.util.Arrays.copyOf(ALWAYS, ALWAYS.length + methods.names.length);
        System.arraycopy(methods.names, 0, names, ALWAYS.length, methods.names.length);
        return names;
    }

    @Override
    public MethodResult callMethod(IComputerAccess computer, ILuaContext context, int index, IArguments arguments) throws LuaException {
        if (index >= ALWAYS.length) {
            return call(methods, index - ALWAYS.length, context, arguments);
        }
        Machine machine = port.machine();
        if (index < 3) {
            return MethodResult.of(machine != null);
        }
        if (machine == null) {
            return MethodResult.of();
        }
        BlockPos corner = ALWAYS[index].contains("Minimum") ? machine.min() : machine.max();
        return MethodResult.of(corner.getX(), corner.getY(), corner.getZ());
    }

    private <M extends Machine> MethodResult call(Methods<M> methods, int index, ILuaContext context, IArguments arguments) throws LuaException {
        Methods.Entry<M> entry = methods.entries[index];
        if (!entry.changes) {
            return MethodResult.of(entry.method.call(machine(methods), arguments));
        }
        arguments.escapes();
        return context.executeMainThreadTask(() -> {
            M machine = machine(methods);
            entry.method.call(machine, arguments);
            machine.level().blockEntityChanged(machine.master().getBlockPos());
            return null;
        });
    }

    private <M extends Machine> M machine(Methods<M> methods) throws LuaException {
        Machine machine = port.machine();
        if (!methods.machine.isInstance(machine)) {
            throw new LuaException("The machine of this computer port is not complete");
        }
        return methods.machine.cast(machine);
    }
}
