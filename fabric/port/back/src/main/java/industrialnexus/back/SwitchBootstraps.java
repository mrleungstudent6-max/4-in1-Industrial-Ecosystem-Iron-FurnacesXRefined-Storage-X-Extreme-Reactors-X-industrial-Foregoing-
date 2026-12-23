package industrialnexus.back;

import java.lang.invoke.CallSite;
import java.lang.invoke.ConstantCallSite;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;

/** What a switch over patterns calls; Java has it from version 21 on only. */
public final class SwitchBootstraps {
    private static final MethodHandle PICK;

    static {
        try {
            PICK = MethodHandles.lookup().findStatic(SwitchBootstraps.class, "pick", MethodType.methodType(int.class, Object[].class, Object.class, int.class));
        } catch (ReflectiveOperationException e) { throw new ExceptionInInitializerError(e); }
    }

    private SwitchBootstraps() {}

    /** For labels that are classes, strings, numbers or (as strings) the names of the constants of an enum that is known here. */
    public static CallSite typeSwitch(MethodHandles.Lookup lookup, String name, MethodType type, Object... labels) {
        return new ConstantCallSite(MethodHandles.insertArguments(PICK, 0, (Object) labels.clone()).asType(type));
    }

    /** Here the strings are the names of constants. */
    public static CallSite enumSwitch(MethodHandles.Lookup lookup, String name, MethodType type, Object... labels) { return typeSwitch(lookup, name, type, labels); }

    private static int pick(Object[] labels, Object value, int from) {
        if (value == null) return -1;
        for (int i = from; i < labels.length; i++) {
            Object label = labels[i];
            if (label instanceof Class<?> c ? c.isInstance(value) : value instanceof Enum<?> e && label instanceof String s ? e.name().equals(s)
                    : value instanceof Character ch && label instanceof Integer n ? ch.charValue() == n.intValue() : label.equals(value)) return i;
        }
        return labels.length;
    }
}
