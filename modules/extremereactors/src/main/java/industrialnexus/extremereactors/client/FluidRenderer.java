package industrialnexus.extremereactors.client;

import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.minecraft.client.renderer.MultiBufferSource;
import industrialnexus.extremereactors.Nbt;
import com.mojang.blaze3d.vertex.PoseStack;
import industrialnexus.extremereactors.entity.PartEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidStack;
import org.jetbrains.annotations.Nullable;

/** Draws the fluid inside a fluidizer. */
final class FluidRenderer implements BlockEntityRenderer<PartEntity> {
    FluidRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(PartEntity entity, float partial, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        int[] b = Nbt.box(entity.shown()).orElse(null);
        if (b == null) {
            return;
        }
        var fluid = BuiltInRegistries.FLUID.get(ResourceLocation.parse(Nbt.getString(entity.shown(), "fluid", "minecraft:water")));
        var look = IClientFluidTypeExtensions.of(fluid);
        if (look.getStillTexture() == null) {
            return;
        }
        float level = entity.shown().getInt("level") / 100f;
        BlockPos at = entity.getBlockPos();
        float gap = 0.01f;
        float bottom = b[1] - at.getY() + gap;
        Boxes.draw(pose, buffers, Boxes.sprite(look.getStillTexture()), look.getTintColor(new FluidStack(fluid, 1)), 0xf000f0, false,
                b[0] - at.getX() + gap, bottom, b[2] - at.getZ() + gap,
                b[3] - at.getX() - gap, bottom + (b[4] - b[1] - 2 * gap) * Math.min(1, level), b[5] - at.getZ() - gap);
    }

    @Override
    public AABB getRenderBoundingBox(PartEntity entity) {
        return Nbt.box(entity.shown())
                .map(b -> new AABB(b[0], b[1], b[2], b[3], b[4], b[5]).minmax(new AABB(entity.getBlockPos()))).orElse(new AABB(entity.getBlockPos()));
    }

    @Override
    public boolean shouldRenderOffScreen(PartEntity entity) {
        return true;
    }
}
