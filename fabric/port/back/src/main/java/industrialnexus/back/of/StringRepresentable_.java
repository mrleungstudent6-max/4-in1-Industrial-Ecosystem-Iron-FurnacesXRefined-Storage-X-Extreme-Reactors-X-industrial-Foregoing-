package industrialnexus.back.of;

import com.mojang.serialization.Codec;
import java.util.function.Supplier;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.StringRepresentable;

public final class StringRepresentable_ {
    private StringRepresentable_() {}

    public static Codec fromValues(Supplier values) {
        StringRepresentable[] all = (StringRepresentable[]) values.get();
        return ExtraCodecs.stringResolverCodec(StringRepresentable::getSerializedName, name -> {
            for (StringRepresentable value : all) if (value.getSerializedName().equals(name)) return value;
            return null;
        });
    }
}
