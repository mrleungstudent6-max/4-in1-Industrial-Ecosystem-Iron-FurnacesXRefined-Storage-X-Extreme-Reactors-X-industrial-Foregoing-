package industrialnexus.extremereactors.recipe;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import industrialnexus.extremereactors.Content;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

public record ReprocessorRecipe(SizedIngredient waste, SizedFluidIngredient fluid, ItemStackTemplate result) implements MachineRecipe {
    public static final int TICKS = 40;
    /** FE per tick. */
    public static final int ENERGY = 25;

    public static final MapCodec<ReprocessorRecipe> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            SizedIngredient.NESTED_CODEC.fieldOf("waste").forGetter(ReprocessorRecipe::waste),
            SizedFluidIngredient.CODEC.fieldOf("fluid").forGetter(ReprocessorRecipe::fluid),
            ItemStackTemplate.CODEC.fieldOf("result").forGetter(ReprocessorRecipe::result)).apply(i, ReprocessorRecipe::new));
    public static final StreamCodec<RegistryFriendlyByteBuf, ReprocessorRecipe> STREAM = StreamCodec.composite(
            SizedIngredient.STREAM_CODEC, ReprocessorRecipe::waste, SizedFluidIngredient.STREAM_CODEC, ReprocessorRecipe::fluid,
            ItemStackTemplate.STREAM_CODEC, ReprocessorRecipe::result, ReprocessorRecipe::new);

    @Override
    public RecipeSerializer<ReprocessorRecipe> getSerializer() {
        return Content.REPROCESSOR_SERIALIZER.get();
    }

    @Override
    public RecipeType<ReprocessorRecipe> getType() {
        return Content.REPROCESSOR_RECIPE.get();
    }
}
