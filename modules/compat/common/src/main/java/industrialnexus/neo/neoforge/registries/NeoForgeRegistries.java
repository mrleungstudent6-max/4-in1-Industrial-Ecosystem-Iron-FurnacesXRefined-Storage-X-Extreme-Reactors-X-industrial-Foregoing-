package industrialnexus.neo.neoforge.registries;

import com.mojang.serialization.MapCodec;
import industrialnexus.neo.neoforge.attachment.AttachmentType;
import industrialnexus.neo.neoforge.common.conditions.ICondition;
import industrialnexus.neo.neoforge.fluids.crafting.FluidIngredientType;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.resources.ResourceKey;

/** Registries that NeoForge adds; the names stay in the {@code neoforge} namespace so that the same data files work. */
public final class NeoForgeRegistries {
    public static final Registry<FluidIngredientType<?>> FLUID_INGREDIENT_TYPES = new RegistryBuilder<>(Keys.FLUID_INGREDIENT_TYPES).sync(true).create();
    public static final Registry<MapCodec<? extends ICondition>> CONDITION_SERIALIZERS = new RegistryBuilder<>(Keys.CONDITION_CODECS).create();
    public static final Registry<AttachmentType<?>> ATTACHMENT_TYPES = new RegistryBuilder<>(Keys.ATTACHMENT_TYPES).create();

    public static final Registry<industrialnexus.neo.neoforge.fluids.FluidType> FLUID_TYPES = new RegistryBuilder<>(Keys.FLUID_TYPES).sync(true).create();

    private NeoForgeRegistries() {}

    /** Makes the registries, so that they are there when the registries are filled. */
    public static void init() {}

    public static final class Keys {
        public static final ResourceKey<Registry<FluidIngredientType<?>>> FLUID_INGREDIENT_TYPES = key("fluid_ingredient_type");
        public static final ResourceKey<Registry<MapCodec<? extends ICondition>>> CONDITION_CODECS = key("condition_codecs");
        public static final ResourceKey<Registry<AttachmentType<?>>> ATTACHMENT_TYPES = key("attachment_types");

        public static final ResourceKey<Registry<industrialnexus.neo.neoforge.fluids.FluidType>> FLUID_TYPES = key("fluid_type");

        private Keys() {}

        private static <T> ResourceKey<Registry<T>> key(String name) { return ResourceKey.createRegistryKey(ResourceLocation.fromNamespaceAndPath("neoforge", name)); }
    }
}
