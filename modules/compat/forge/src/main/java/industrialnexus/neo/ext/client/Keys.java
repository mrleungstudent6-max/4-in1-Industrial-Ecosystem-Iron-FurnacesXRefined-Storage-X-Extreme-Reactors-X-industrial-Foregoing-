package industrialnexus.neo.ext.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.client.settings.IKeyConflictContext;
import net.minecraftforge.client.settings.KeyModifier;

/** The constructors of keys that Forge has with one more parameter than NeoForge. */
public final class Keys {
    private Keys() {}

    public static KeyMapping key(String name, int key, KeyMapping.Category category) { return new KeyMapping(name, key, category); }

    public static KeyMapping key(String name, InputConstants.Type type, int key, KeyMapping.Category category) { return new KeyMapping(name, type, key, category); }

    public static KeyMapping key(String name, IKeyConflictContext context, InputConstants.Key key, KeyMapping.Category category) { return new KeyMapping(name, context, key, category, 0); }

    public static KeyMapping key(String name, IKeyConflictContext context, KeyModifier modifier, InputConstants.Type type, int key, KeyMapping.Category category) { return new KeyMapping(name, context, modifier, type, key, category, 0); }
}
