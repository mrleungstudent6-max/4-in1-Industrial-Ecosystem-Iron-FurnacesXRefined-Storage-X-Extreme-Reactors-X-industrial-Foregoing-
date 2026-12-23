package industrialnexus.extremereactors.recipe;

import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.HolderLookup;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.level.Level;

import java.util.List;

/** A recipe that a machine looks up itself, so nothing of the crafting table side of recipes is used. */
public interface MachineRecipe extends Recipe<CraftingInput> {
    static <T extends MachineRecipe> List<T> all(ServerLevel level, RecipeType<T> type) {
        return level.getRecipeManager().getAllRecipesFor(type).stream().map(RecipeHolder::value).toList();
    }

    @Override
    default boolean matches(CraftingInput input, Level level) {
        return false;
    }

    @Override
    default ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
        return ItemStack.EMPTY;
    }

    @Override
    default ItemStack getResultItem(HolderLookup.Provider registries) {
        return ItemStack.EMPTY;
    }

    @Override
    default boolean canCraftInDimensions(int width, int height) {
        return false;
    }

    @Override
    default boolean isSpecial() {
        return true;
    }

    record Serializer<T extends MachineRecipe>(MapCodec<T> codec, StreamCodec<RegistryFriendlyByteBuf, T> streamCodec) implements RecipeSerializer<T> {
    }
}
