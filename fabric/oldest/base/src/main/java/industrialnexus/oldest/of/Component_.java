package industrialnexus.oldest.of;

import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.network.chat.TranslatableComponent;

public final class Component_ {
    private Component_() {}

    public static MutableComponent literal(String text) { return new TextComponent(text); }

    public static MutableComponent translatable(String key) { return new TranslatableComponent(key); }

    public static MutableComponent translatable(String key, Object[] values) { return new TranslatableComponent(key, values); }

    public static MutableComponent empty() { return new TextComponent(""); }
}
