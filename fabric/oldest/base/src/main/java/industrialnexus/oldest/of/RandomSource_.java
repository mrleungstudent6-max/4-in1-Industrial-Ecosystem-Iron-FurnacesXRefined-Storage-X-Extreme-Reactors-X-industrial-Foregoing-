package industrialnexus.oldest.of;

import java.util.Random;

public final class RandomSource_ {
    private RandomSource_() {}

    public static Random create() { return new Random(); }

    public static Random create(long seed) { return new Random(seed); }

    public static int nextIntBetweenInclusive(Random random, int from, int to) { return random.nextInt(to - from + 1) + from; }

    public static double triangle(Random random, double middle, double reach) { return middle + reach * (random.nextDouble() - random.nextDouble()); }
}
