package industrialnexus.back;

@FunctionalInterface
public interface StreamDecoder<I, T> { T decode(I in); }
