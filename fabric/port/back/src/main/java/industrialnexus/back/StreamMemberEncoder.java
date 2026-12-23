package industrialnexus.back;

@FunctionalInterface
public interface StreamMemberEncoder<O, T> { void encode(T value, O out); }
