package industrialnexus.neo.ext;

import java.util.function.Predicate;

/** Methods that NeoForge adds to text boxes. */
public interface IEditBoxExt {
    /** Text that does not pass is not taken. */
    default void setFilter(Predicate<String> filter) { throw new AssertionError(); }
}
