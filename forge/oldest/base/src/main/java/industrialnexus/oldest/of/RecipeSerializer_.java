package industrialnexus.oldest.of;

import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeSerializer;
import org.jetbrains.annotations.Nullable;

/** On Forge of 1.18.2 everything that is registered knows its name. */
public final class RecipeSerializer_ {
    private static final Map<RecipeSerializer<?>, ResourceLocation> NAMES = Collections.synchronizedMap(new WeakHashMap<>());

    private RecipeSerializer_() {}

    public static @Nullable ResourceLocation impl_getRegistryName(RecipeSerializer serializer) { return NAMES.get(serializer); }

    public static Object impl_setRegistryName(RecipeSerializer serializer, ResourceLocation name) {
        ResourceLocation before = NAMES.putIfAbsent(serializer, name);
        if (before != null && !before.equals(name)) throw new IllegalStateException("Already named " + before + ", not " + name);
        return serializer;
    }

    public static Class impl_getRegistryType(RecipeSerializer serializer) { return RecipeSerializer.class; }
}
