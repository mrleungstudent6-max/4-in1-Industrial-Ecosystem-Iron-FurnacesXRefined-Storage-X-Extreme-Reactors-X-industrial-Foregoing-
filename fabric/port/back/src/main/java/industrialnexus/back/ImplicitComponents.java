package industrialnexus.back;

/** A block entity that keeps something that its item has. */
public interface ImplicitComponents {
    default void applyImplicitComponents(BlockEntity$DataComponentInput input) {}

    default void collectImplicitComponents(DataComponentMap.Builder builder) {}
}
