package industrialnexus.back;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.saveddata.SavedData;
import org.jetbrains.annotations.Nullable;

/** Parameters that the methods in rules.txt have only in one of the versions. */
public final class Adapt {
    private Adapt() {}

    public static HolderLookup.Provider provider(BlockEntity entity) { return entity.getLevel() == null ? Back.registries() : entity.getLevel().registryAccess(); }

    public static HolderLookup.Provider provider(SavedData data) { return Back.registries(); }

    public static RegistryAccess access(HolderLookup.Provider provider) { return Back.access(provider); }

    public static @Nullable Level level(Item$TooltipContext context) { return context.level(); }

    public static @Nullable BlockGetter getter(Item$TooltipContext context) { return context.level(); }

    public static Item$TooltipContext tooltip(@Nullable Level level) { return Item$TooltipContext.of(level); }

    public static Item$TooltipContext tooltip(@Nullable BlockGetter level) { return Item$TooltipContext.of(level instanceof Level l ? l : null); }

    public static @Nullable LivingEntity nobody() { return null; }

    public static @Nullable Player noPlayer() { return null; }

    public static double zero() { return 0; }

    public static BlockGetter empty() { return EmptyBlockGetter.INSTANCE; }

    public static BlockPos origin() { return BlockPos.ZERO; }

    public static InteractionHand mainHand() { return InteractionHand.MAIN_HAND; }

    public static ResourceLocation unnamed() { return RecipeIds.current(); }

    public static Container container(RecipeInput input) { return Inputs.container(input); }

    public static Container container(SingleRecipeInput input) { return Inputs.container(input); }

    public static CraftingContainer grid(CraftingInput input) { return (CraftingContainer) Inputs.container(input); }

    public static RecipeInput input(Container container) { return Inputs.input(container); }

    public static CraftingInput crafting(CraftingContainer container) { return Inputs.crafting(container); }

    public static int width(ShapedRecipePattern pattern) { return pattern.width(); }

    public static int height(ShapedRecipePattern pattern) { return pattern.height(); }

    public static NonNullList ingredients(ShapedRecipePattern pattern) { return pattern.ingredients(); }

    public static SynchedEntityData$Builder builder(Entity entity) { return new SynchedEntityData$Builder(entity.getEntityData()); }

    public static float red(int color) { return (color >> 16 & 255) / 255f; }

    public static float green(int color) { return (color >> 8 & 255) / 255f; }

    public static float blue(int color) { return (color & 255) / 255f; }

    public static float alpha(int color) { return (color >>> 24) / 255f; }

    public static int color(float red, float green, float blue, float alpha) { return (int) (alpha * 255) << 24 | (int) (red * 255) << 16 | (int) (green * 255) << 8 | (int) (blue * 255); }
}
