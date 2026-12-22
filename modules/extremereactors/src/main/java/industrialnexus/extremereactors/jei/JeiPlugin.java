package industrialnexus.extremereactors.jei;

import industrialnexus.extremereactors.Content;
import industrialnexus.extremereactors.ExtremeReactors;
import industrialnexus.extremereactors.client.ClientSetup;
import industrialnexus.extremereactors.recipe.FluidizerRecipe;
import industrialnexus.extremereactors.recipe.MachineRecipe;
import industrialnexus.extremereactors.recipe.ReprocessorRecipe;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.IRecipeSlotBuilder;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;
import mezz.jei.api.recipe.types.IRecipeHolderType;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.fluids.FluidStackTemplate;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

import java.util.List;

/** Shows the recipes of the reprocessor and the fluidizer in JEI. */
@mezz.jei.api.JeiPlugin
public final class JeiPlugin implements IModPlugin {
    private interface Layout<T> {
        void slots(IRecipeLayoutBuilder builder, T recipe);
    }

    private static final class Category<T extends MachineRecipe> extends AbstractRecipeCategory<RecipeHolder<T>> {
        private final Layout<T> layout;
        private final java.util.function.ToIntFunction<T> ticks;

        Category(IGuiHelper gui, RecipeType<T> type, String machine, String title, java.util.function.ToIntFunction<T> ticks, Layout<T> layout) {
            super(IRecipeHolderType.create(type), Component.translatable("compat.bigreactors.jei." + machine + ".recipecategory." + title),
                    gui.createDrawableItemLike(Content.item(machine + "controller")), 120, 34);
            this.layout = layout;
            this.ticks = ticks;
        }

        @Override
        public void setRecipe(IRecipeLayoutBuilder builder, RecipeHolder<T> recipe, IFocusGroup focuses) {
            layout.slots(builder, recipe.value());
        }

        @Override
        public void createRecipeExtras(IRecipeExtrasBuilder builder, RecipeHolder<T> recipe, IFocusGroup focuses) {
            builder.addAnimatedRecipeArrow(ticks.applyAsInt(recipe.value())).setPosition(56, 9);
        }
    }

    private static void input(IRecipeLayoutBuilder builder, int x, SizedIngredient ingredient) {
        builder.addInputSlot(x, 9).setStandardSlotBackground().addItemStacks(ingredient.ingredient().items()
                .map(item -> new ItemStack(item, ingredient.count())).toList());
    }

    private static void input(IRecipeLayoutBuilder builder, int x, SizedFluidIngredient ingredient) {
        IRecipeSlotBuilder slot = builder.addInputSlot(x, 9).setStandardSlotBackground().setFluidRenderer(ingredient.amount(), false, 16, 16);
        ingredient.ingredient().fluids().forEach(fluid -> slot.addFluidStack(fluid.value(), ingredient.amount()));
    }

    private static void output(IRecipeLayoutBuilder builder, FluidStackTemplate result) {
        builder.addOutputSlot(96, 9).setStandardSlotBackground().setFluidRenderer(result.amount(), false, 16, 16)
                .addFluidStack(result.fluid().value(), result.amount());
    }

    @Override
    public Identifier getPluginUid() {
        return ExtremeReactors.id("jei");
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        IGuiHelper gui = registration.getJeiHelpers().getGuiHelper();
        registration.addRecipeCategories(
                new Category<>(gui, Content.REPROCESSOR_RECIPE.get(), "reprocessor", "title", r -> ReprocessorRecipe.TICKS, (builder, recipe) -> {
                    input(builder, 6, recipe.waste());
                    input(builder, 28, recipe.fluid());
                    builder.addOutputSlot(96, 9).setStandardSlotBackground().add(recipe.result().create());
                }),
                new Category<>(gui, Content.FLUIDIZER_SOLID_RECIPE.get(), "fluidizer", "solid.title", FluidizerRecipe::ticks, (builder, recipe) -> {
                    input(builder, 28, recipe.ingredient());
                    output(builder, recipe.result());
                }),
                new Category<>(gui, Content.FLUIDIZER_SOLID_MIX_RECIPE.get(), "fluidizer", "solidmixing.title", FluidizerRecipe::ticks, (builder, recipe) -> {
                    input(builder, 6, recipe.ingredient1());
                    input(builder, 28, recipe.ingredient2());
                    output(builder, recipe.result());
                }),
                new Category<>(gui, Content.FLUIDIZER_FLUID_MIX_RECIPE.get(), "fluidizer", "fluidmixing.title", FluidizerRecipe::ticks, (builder, recipe) -> {
                    input(builder, 6, recipe.ingredient1());
                    input(builder, 28, recipe.ingredient2());
                    output(builder, recipe.result());
                }));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        add(registration, Content.REPROCESSOR_RECIPE.get());
        add(registration, Content.FLUIDIZER_SOLID_RECIPE.get());
        add(registration, Content.FLUIDIZER_SOLID_MIX_RECIPE.get());
        add(registration, Content.FLUIDIZER_FLUID_MIX_RECIPE.get());
    }

    private static <T extends MachineRecipe> void add(IRecipeRegistration registration, RecipeType<T> type) {
        registration.addRecipes(IRecipeHolderType.create(type), List.copyOf(ClientSetup.recipes().byType(type)));
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addCraftingStation(IRecipeHolderType.create(Content.REPROCESSOR_RECIPE.get()), Content.item("reprocessorcontroller"));
        for (RecipeType<?> type : List.of(Content.FLUIDIZER_SOLID_RECIPE.get(), Content.FLUIDIZER_SOLID_MIX_RECIPE.get(), Content.FLUIDIZER_FLUID_MIX_RECIPE.get())) {
            station(registration, type);
        }
    }

    @SuppressWarnings("unchecked")
    private static <T extends MachineRecipe> void station(IRecipeCatalystRegistration registration, RecipeType<?> type) {
        registration.addCraftingStation(IRecipeHolderType.create((RecipeType<T>) type), Content.item("fluidizercontroller"));
    }
}
