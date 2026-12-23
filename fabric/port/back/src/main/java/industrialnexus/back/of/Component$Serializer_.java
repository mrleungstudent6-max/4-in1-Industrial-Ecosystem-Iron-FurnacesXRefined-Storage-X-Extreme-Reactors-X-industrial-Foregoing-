package industrialnexus.back.of;

import net.minecraft.core.HolderLookup;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

public final class Component$Serializer_ {
    private Component$Serializer_() {}

    public static MutableComponent fromJson(String json, HolderLookup.Provider registries) { return Component.Serializer.fromJson(json); }

    public static String toJson(Component text, HolderLookup.Provider registries) { return Component.Serializer.toJson(text); }
}
