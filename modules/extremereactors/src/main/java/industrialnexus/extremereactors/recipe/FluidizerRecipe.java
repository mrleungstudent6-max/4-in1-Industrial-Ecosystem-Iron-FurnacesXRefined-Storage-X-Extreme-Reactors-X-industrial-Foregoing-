package industrialnexus.extremereactors.recipe;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import industrialnexus.extremereactors.Config;
import industrialnexus.extremereactors.Content;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.fluids.FluidStackTemplate;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

public interface FluidizerRecipe extends MachineRecipe {
    FluidStackTemplate result();

    int ticks();

    default int energyPerTick() {
        return Config.FLUIDIZER_ENERGY.get() * Math.max(1, (result().amount() + 999) / 1000);
    }

    /** Melts one item. */
    record Solid(SizedIngredient ingredient, FluidStackTemplate result) implements FluidizerRecipe {
        public static final MapCodec<Solid> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
                SizedIngredient.NESTED_CODEC.fieldOf("ingredient").forGetter(Solid::ingredient),
                FluidStackTemplate.CODEC.fieldOf("result").forGetter(Solid::result)).apply(i, Solid::new));
        public static final StreamCodec<RegistryFriendlyByteBuf, Solid> STREAM = StreamCodec.composite(
                SizedIngredient.STREAM_CODEC, Solid::ingredient, FluidStackTemplate.STREAM_CODEC, Solid::result, Solid::new);

        @Override
        public int ticks() {
            return 40;
        }

        @Override
        public RecipeSerializer<Solid> getSerializer() {
            return Content.FLUIDIZER_SOLID_SERIALIZER.get();
        }

        @Override
        public RecipeType<Solid> getType() {
            return Content.FLUIDIZER_SOLID_RECIPE.get();
        }
    }

    /** Melts two items together. */
    record SolidMix(SizedIngredient ingredient1, SizedIngredient ingredient2, FluidStackTemplate result) implements FluidizerRecipe {
        public static final MapCodec<SolidMix> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
                SizedIngredient.NESTED_CODEC.fieldOf("ingredient1").forGetter(SolidMix::ingredient1),
                SizedIngredient.NESTED_CODEC.fieldOf("ingredient2").forGetter(SolidMix::ingredient2),
                FluidStackTemplate.CODEC.fieldOf("result").forGetter(SolidMix::result)).apply(i, SolidMix::new));
        public static final StreamCodec<RegistryFriendlyByteBuf, SolidMix> STREAM = StreamCodec.composite(
                SizedIngredient.STREAM_CODEC, SolidMix::ingredient1, SizedIngredient.STREAM_CODEC, SolidMix::ingredient2,
                FluidStackTemplate.STREAM_CODEC, SolidMix::result, SolidMix::new);

        @Override
        public int ticks() {
            return 80;
        }

        @Override
        public RecipeSerializer<SolidMix> getSerializer() {
            return Content.FLUIDIZER_SOLID_MIX_SERIALIZER.get();
        }

        @Override
        public RecipeType<SolidMix> getType() {
            return Content.FLUIDIZER_SOLID_MIX_RECIPE.get();
        }
    }

    /** Mixes two fluids. */
    record FluidMix(SizedFluidIngredient ingredient1, SizedFluidIngredient ingredient2, FluidStackTemplate result) implements FluidizerRecipe {
        public static final MapCodec<FluidMix> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
                SizedFluidIngredient.CODEC.fieldOf("ingredient1").forGetter(FluidMix::ingredient1),
                SizedFluidIngredient.CODEC.fieldOf("ingredient2").forGetter(FluidMix::ingredient2),
                FluidStackTemplate.CODEC.fieldOf("result").forGetter(FluidMix::result)).apply(i, FluidMix::new));
        public static final StreamCodec<RegistryFriendlyByteBuf, FluidMix> STREAM = StreamCodec.composite(
                SizedFluidIngredient.STREAM_CODEC, FluidMix::ingredient1, SizedFluidIngredient.STREAM_CODEC, FluidMix::ingredient2,
                FluidStackTemplate.STREAM_CODEC, FluidMix::result, FluidMix::new);

        @Override
        public int ticks() {
            return 80;
        }

        @Override
        public RecipeSerializer<FluidMix> getSerializer() {
            return Content.FLUIDIZER_FLUID_MIX_SERIALIZER.get();
        }

        @Override
        public RecipeType<FluidMix> getType() {
            return Content.FLUIDIZER_FLUID_MIX_RECIPE.get();
        }
    }
}
