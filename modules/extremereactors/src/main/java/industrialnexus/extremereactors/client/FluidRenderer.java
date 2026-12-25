package industrialnexus.extremereactors.client;

import industrialnexus.storage.Nbt;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import com.mojang.blaze3d.vertex.PoseStack;
import industrialnexus.extremereactors.entity.PartEntity;
import net.minecraft.client.Minecraft;
import industrialnexus.extremereactors.client.past.SubmitNodeCollector;
import industrialnexus.extremereactors.client.past.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import industrialnexus.extremereactors.client.past.BlockEntityRenderState;
import industrialnexus.extremereactors.client.past.CrumblingOverlay;
import industrialnexus.extremereactors.client.past.CameraRenderState;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidStack;
import org.jspecify.annotations.Nullable;

/** Draws the fluid inside a fluidizer. */
final class FluidRenderer implements BlockEntityRenderer<PartEntity, FluidRenderer.State> {
    static final class State extends BlockEntityRenderState {
        int @Nullable [] box;
        float level;
        @Nullable TextureAtlasSprite sprite;
        int color;
    }

    FluidRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(PartEntity entity, State state, float partial, Vec3 camera, @Nullable CrumblingOverlay crumbling) {
        BlockEntityRenderer.super.extractRenderState(entity, state, partial, camera, crumbling);
        state.box = industrialnexus.storage.Nbt.getIntArray(entity.shown(), "box").filter(b -> b.length == 6).orElse(null);
        if (state.box != null) {
            state.level = Nbt.getIntOr(entity.shown(), "level", 0) / 100f;
            var fluid = BuiltInRegistries.FLUID.getValue(ResourceLocation.parse(Nbt.getStringOr(entity.shown(), "fluid", "minecraft:water")));
            var stack = new FluidStack(fluid, 1);
            var extensions = IClientFluidTypeExtensions.of(fluid);
            state.sprite = Minecraft.getInstance().getModelManager().getAtlas(net.minecraft.client.renderer.texture.TextureAtlas.LOCATION_BLOCKS).getSprite(extensions.getStillTexture(stack));
            state.color = extensions.getTintColor(stack);
        }
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        if (state.box != null && state.sprite != null) {
            BlockPos at = state.blockPos;
            int[] b = state.box;
            float gap = 0.01f;
            float bottom = b[1] - at.getY() + gap;
            Boxes.submit(pose, collector, state.sprite, state.color, 0xf000f0, false,
                    b[0] - at.getX() + gap, bottom, b[2] - at.getZ() + gap,
                    b[3] - at.getX() - gap, bottom + (b[4] - b[1] - 2 * gap) * Math.min(1, state.level), b[5] - at.getZ() - gap);
        }
    }

    @Override
    public AABB getRenderBoundingBox(PartEntity entity) {
        return industrialnexus.storage.Nbt.getIntArray(entity.shown(), "box").filter(b -> b.length == 6)
                .map(b -> new AABB(b[0], b[1], b[2], b[3], b[4], b[5]).minmax(new AABB(entity.getBlockPos()))).orElse(new AABB(entity.getBlockPos()));
    }

    @Override
    public boolean shouldRenderOffScreen(PartEntity entity) {
        return true;
    }
}
