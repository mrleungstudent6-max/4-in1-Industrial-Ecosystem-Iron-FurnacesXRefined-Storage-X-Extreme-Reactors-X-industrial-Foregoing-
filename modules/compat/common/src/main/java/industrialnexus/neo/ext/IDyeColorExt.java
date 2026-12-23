package industrialnexus.neo.ext;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;

public interface IDyeColorExt {
    default TagKey<Item> getTag() { return TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", "dyes/" + ((DyeColor) this).getSerializedName())); }
}
