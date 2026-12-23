package industrialnexus.back;

@FunctionalInterface
public interface StreamEncoder<O, T> { void encode(O out, T value); }
