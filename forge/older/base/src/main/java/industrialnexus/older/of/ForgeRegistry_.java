package industrialnexus.older.of;

import java.lang.reflect.Method;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.registries.ForgeRegistry;

/** Later versions let everyone give an entry its former name. */
public final class ForgeRegistry_ {
    private ForgeRegistry_() {}

    public static void addAlias(ForgeRegistry<?> registry, ResourceLocation old, ResourceLocation now) {
        try {
            Method method = ForgeRegistry.class.getDeclaredMethod("addAlias", ResourceLocation.class, ResourceLocation.class);
            method.setAccessible(true);
            method.invoke(registry, old, now);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }
}
