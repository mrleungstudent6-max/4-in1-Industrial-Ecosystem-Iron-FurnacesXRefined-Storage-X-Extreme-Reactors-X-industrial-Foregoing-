package industrialnexus.older;

/** Whether a slot lights up under the mouse. */
public interface SlotLook {
    default boolean isHighlightable() { return true; }
}
