package industrialnexus.storage;

/** Something that can be saved and loaded. */
public interface ValueIOSerializable {
    void serialize(ValueOutput output);
    void deserialize(ValueInput input);
}
