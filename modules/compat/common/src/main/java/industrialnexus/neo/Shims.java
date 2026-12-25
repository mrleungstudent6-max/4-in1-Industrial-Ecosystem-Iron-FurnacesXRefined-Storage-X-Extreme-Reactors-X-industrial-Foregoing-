package industrialnexus.neo;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.FullChunkStatus;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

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

    public static net.minecraft.tags.TagKey<net.minecraft.world.item.Item> itemTag(ResourceLocation id) { return net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, id); }
}
