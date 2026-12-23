package industrialnexus.back.of;

public final class Math_ {
    private Math_() {}

    public static int ceilDiv(int a, int b) { return -Math.floorDiv(-a, b); }

    public static double clamp(double value, double min, double max) { return Math.min(max, Math.max(value, min)); }

    public static int clamp(long value, int min, int max) { return (int) Math.min(max, Math.max(value, min)); }

    public static long clamp(long value, long min, long max) { return Math.min(max, Math.max(value, min)); }

    public static float clamp(float value, float min, float max) { return Math.min(max, Math.max(value, min)); }
}
