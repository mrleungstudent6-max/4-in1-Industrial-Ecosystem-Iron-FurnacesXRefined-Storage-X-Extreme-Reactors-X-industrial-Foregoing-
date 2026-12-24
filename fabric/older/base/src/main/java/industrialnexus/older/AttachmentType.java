package industrialnexus.older;

import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;

/** Something that a player keeps until the game ends. */
public final class AttachmentType<T> {
    final Map<Object, T> values = Collections.synchronizedMap(new WeakHashMap<>());
}
