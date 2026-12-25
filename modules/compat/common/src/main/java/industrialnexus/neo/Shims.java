package industrialnexus.neo;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.FullChunkStatus;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

import java.util.Set;
import java.util.function.Supplier;

/** In place of static methods and constructors that NeoForge adds to classes of the game. The build puts these calls into the sources. */
public final class Shims {
    private Shims() {}

    public static CreativeModeTab.Builder creativeTab() { return new CreativeModeTab.Builder(CreativeModeTab.Row.TOP, -1); }

    public static <T extends BlockEntity> BlockEntityType<T> blockEntityType(BlockEntityType.BlockEntitySupplier<? extends T> factory, Block... blocks) { return new BlockEntityType<>(factory, Set.of(blocks)); }

    public static <T extends BlockEntity> BlockEntityType<T> blockEntityType(BlockEntityType.BlockEntitySupplier<? extends T> factory, Set<Block> blocks) { return new BlockEntityType<>(factory, blocks); }

    public static <T extends Recipe<?>> RecipeType<T> recipeType(ResourceLocation id) {
        return new RecipeType<>() {
            @Override
            public String toString() { return id.toString(); }
        };
    }

    /** Vanilla makes such data without telling for which level. */
    public static <T extends SavedData> SavedDataType<T> savedData(String id, net.minecraft.server.level.ServerLevel level, java.util.function.Function<net.minecraft.server.level.ServerLevel, T> factory, java.util.function.Function<net.minecraft.server.level.ServerLevel, Codec<T>> codec) {
        return savedData(id, () -> factory.apply(level), codec.apply(level));
    }

    /** Vanilla asks for a data fixer type; this one has no fixes for unknown data. */
    public static <T extends SavedData> SavedDataType<T> savedData(String id, Supplier<T> factory, Codec<T> codec) {
        return new SavedDataType<>(id, factory, codec, DataFixTypes.SAVED_DATA_COMMAND_STORAGE);
    }

    public static <T extends SavedData> SavedDataType<T> savedData(String id, Supplier<T> factory, Codec<T> codec, @org.jspecify.annotations.Nullable DataFixTypes fixes) { return savedData(id, factory, codec); }

    public static net.minecraft.tags.TagKey<net.minecraft.world.item.Item> itemTag(ResourceLocation id) { return net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, id); }
}
