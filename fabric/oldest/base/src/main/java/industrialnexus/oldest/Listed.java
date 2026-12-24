package industrialnexus.oldest;

import industrialnexus.oldest.of.Storage_;
import java.util.Iterator;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;

/** A storage of a module. It says what is in it without a transaction. */
public interface Listed {
    /** For those that leave this to a class of Fabric. */
    default Iterator iterator() { return Storage_.look((Storage<?>) this); }
}
