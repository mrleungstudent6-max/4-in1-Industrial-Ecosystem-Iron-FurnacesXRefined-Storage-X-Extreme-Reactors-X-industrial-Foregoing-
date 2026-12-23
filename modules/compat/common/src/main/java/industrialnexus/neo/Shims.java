package industrialnexus.neo;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

import java.util.Set;

/** In place of static methods and constructors that NeoForge adds to classes of the game. The build puts these calls into the sources. */
public final class Shims {
    /** An ingredient of one item or tag, next to other fields. */
    public static final MapCodec<Ingredient> INGREDIENT = Codec.mapEither(ItemStack.ITEM_NON_AIR_CODEC.fieldOf("item"), TagKey.codec(Registries.ITEM).fieldOf("tag")).flatXmap(
            either -> DataResult.success(either.map(item -> Ingredient.of(item.value()), Ingredient::of)),
            ingredient -> ingredient.values.length == 1 && ingredient.values[0] instanceof Ingredient.TagValue tag ? DataResult.success(Either.right(tag.tag()))
                    : ingredient.values.length == 1 && ingredient.values[0] instanceof Ingredient.ItemValue item ? DataResult.success(Either.left(item.item().getItemHolder())) : DataResult.error(() -> "More than one item or tag"));

    private Shims() {}

    public static CreativeModeTab.Builder creativeTab() { return new CreativeModeTab.Builder(CreativeModeTab.Row.TOP, -1); }

    public static <T extends BlockEntity> BlockEntityType<T> blockEntityType(BlockEntityType.BlockEntitySupplier<? extends T> factory, Block... blocks) { return new BlockEntityType<>(factory, Set.of(blocks), null); }

    public static <T extends BlockEntity> BlockEntityType<T> blockEntityType(BlockEntityType.BlockEntitySupplier<? extends T> factory, Set<Block> blocks) { return new BlockEntityType<>(factory, blocks, null); }

    public static <T extends Recipe<?>> RecipeType<T> recipeType(ResourceLocation id) {
        return new RecipeType<>() {
            @Override
            public String toString() { return id.toString(); }
        };
    }

    public static net.minecraft.tags.TagKey<net.minecraft.world.item.Item> itemTag(ResourceLocation id) { return net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, id); }
}
