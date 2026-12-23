package industrialnexus.back.of;

import java.util.HashMap;

public final class HashMap_ {
    private HashMap_() {}

    public static HashMap newHashMap(int size) { return new HashMap((int) Math.ceil(size / 0.75)); }
}
