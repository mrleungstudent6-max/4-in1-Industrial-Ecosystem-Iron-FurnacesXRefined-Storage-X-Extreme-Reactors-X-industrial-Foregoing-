package industrialnexus.back.of;

import java.util.HashSet;

public final class HashSet_ {
    private HashSet_() {}

    public static HashSet newHashSet(int size) { return new HashSet((int) Math.ceil(size / 0.75)); }
}
