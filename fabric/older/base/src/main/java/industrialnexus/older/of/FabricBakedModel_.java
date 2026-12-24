package industrialnexus.older.of;

import java.util.function.Supplier;
import net.fabricmc.fabric.api.renderer.v1.model.FabricBakedModel;
import net.fabricmc.fabric.api.renderer.v1.render.RenderContext;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;

public final class FabricBakedModel_ {
    private FabricBakedModel_() {}

    public static boolean impl_isVanillaAdapter(FabricBakedModel model) { return true; }

    public static void impl_emitBlockQuads(FabricBakedModel model, BlockAndTintGetter level, BlockState state, BlockPos pos, Supplier random, RenderContext context) { context.fallbackConsumer().accept((BakedModel) model); }

    public static void impl_emitItemQuads(FabricBakedModel model, ItemStack stack, Supplier random, RenderContext context) { context.fallbackConsumer().accept((BakedModel) model); }
}
