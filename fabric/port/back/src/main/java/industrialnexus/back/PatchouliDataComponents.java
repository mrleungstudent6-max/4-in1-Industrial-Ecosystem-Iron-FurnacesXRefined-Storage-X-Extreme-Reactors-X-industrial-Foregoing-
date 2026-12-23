package industrialnexus.back;

import net.minecraft.resources.ResourceLocation;

public final class PatchouliDataComponents {
    public static final DataComponentType<ResourceLocation> BOOK = net.minecraft.core.Registry.register(Components.REGISTRY, new ResourceLocation("patchouli", "book"), DataComponentType.vanilla(ResourceLocation.CODEC, root -> root.contains("patchouli:book") ? ResourceLocation.tryParse(root.getString("patchouli:book")) : null,
            (root, value) -> DataComponents.put(root, "patchouli:book", value == null ? null : net.minecraft.nbt.StringTag.valueOf(value.toString()))));

    static void init() {}

    private PatchouliDataComponents() {}
}
