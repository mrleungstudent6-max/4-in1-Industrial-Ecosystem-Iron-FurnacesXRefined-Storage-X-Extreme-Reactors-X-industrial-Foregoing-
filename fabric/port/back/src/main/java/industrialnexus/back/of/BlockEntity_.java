package industrialnexus.back.of;

import industrialnexus.back.BlockEntity$DataComponentInput;
import industrialnexus.back.DataComponentMap;
import industrialnexus.back.DataComponentType;
import industrialnexus.back.ImplicitComponents;
import java.util.Map;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.Nullable;

public final class BlockEntity_ {
    private BlockEntity_() {}

    public static void super_applyImplicitComponents(BlockEntity entity, BlockEntity$DataComponentInput input) {}

    public static void super_collectImplicitComponents(BlockEntity entity, DataComponentMap.Builder builder) {}

    public static void applyComponentsFromItemStack(BlockEntity entity, ItemStack stack) { if (entity instanceof ImplicitComponents i) i.applyImplicitComponents(new BlockEntity$DataComponentInput(stack)); }

    /** What the item of a block entity gets besides its data. */
    public static Map<DataComponentType<?>, Object> collected(BlockEntity entity) {
        DataComponentMap.Builder builder = DataComponentMap.builder();
        if (entity instanceof ImplicitComponents i) i.collectImplicitComponents(builder);
        return builder.values();
    }

    public static void saveToItem(BlockEntity entity, ItemStack stack, HolderLookup.Provider registries) {
        entity.saveToItem(stack);
        collected(entity).forEach((type, value) -> ItemStack_.set(stack, type, value));
    }

    public static @Nullable Component parseCustomNameSafe(String json, HolderLookup.Provider registries) {
        try {
            return Component.Serializer.fromJson(json);
        } catch (RuntimeException e) { return null; }
    }
}
