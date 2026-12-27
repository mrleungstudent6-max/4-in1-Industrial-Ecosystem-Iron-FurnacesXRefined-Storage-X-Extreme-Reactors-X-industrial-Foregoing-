package industrialnexus.neo.ext.client;

import com.mojang.blaze3d.vertex.PoseStack;
import industrialnexus.neo.fml.ModLoader;
import industrialnexus.neo.neoforge.client.event.RenderHighlightEvent;
import industrialnexus.neo.neoforge.common.NeoForge;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.phys.BlockHitResult;


public final class ClientHooks {
    /** How fluids look and act on the camera. Milk is the one the layer brings itself. */
    public static final java.util.Map<industrialnexus.neo.neoforge.fluids.FluidType, industrialnexus.neo.neoforge.client.extensions.common.IClientFluidTypeExtensions> FLUID_TYPES = new java.util.concurrent.ConcurrentHashMap<>();

    private ClientHooks() {}

    /** Screens, which can only be named once the menus are there. */
    public static void registerScreens() { ModLoader.post(new industrialnexus.neo.neoforge.client.event.RegisterMenuScreensEvent(net.minecraft.client.gui.screens.MenuScreens.SCREENS)); }

    /** Asks the mods how their fluids look. */
    public static void registerFluids() {
        FLUID_TYPES.put(industrialnexus.neo.neoforge.common.NeoForgeMod.MILK_TYPE.get(), new industrialnexus.neo.neoforge.client.extensions.common.IClientFluidTypeExtensions() {
            @Override
            public net.minecraft.resources.ResourceLocation getStillTexture() { return milk("still"); }

            @Override
            public net.minecraft.resources.ResourceLocation getFlowingTexture() { return milk("flowing"); }
        });
        ModLoader.post(new industrialnexus.neo.neoforge.client.extensions.common.RegisterClientExtensionsEvent());
    }

    private static net.minecraft.resources.ResourceLocation milk(String name) { return net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("industrialnexus", "block/milk_" + name); }

    public static net.minecraft.world.item.crafting.RecipeMap recipes(java.util.Collection<net.minecraft.world.item.crafting.RecipeHolder<?>> recipes) {
        var byType = com.google.common.collect.ImmutableMultimap.<net.minecraft.world.item.crafting.RecipeType<?>, net.minecraft.world.item.crafting.RecipeHolder<?>>builder();
        var byKey = new java.util.LinkedHashMap<net.minecraft.resources.ResourceKey<net.minecraft.world.item.crafting.Recipe<?>>, net.minecraft.world.item.crafting.RecipeHolder<?>>();
        for (var recipe : recipes) if (byKey.put(recipe.id(), recipe) == null) byType.put(recipe.value().getType(), recipe);
        return new net.minecraft.world.item.crafting.RecipeMap(byType.build(), byKey);
    }

    /** @return true if vanilla should not draw its outline */
    public static boolean renderOutline(net.minecraft.client.renderer.LevelRenderer renderer, Camera camera, PoseStack pose, MultiBufferSource.BufferSource buffers, boolean translucent) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null || !(minecraft.hitResult instanceof BlockHitResult hit) || hit.getType() != net.minecraft.world.phys.HitResult.Type.BLOCK) return false;
        if (net.minecraft.client.renderer.ItemBlockRenderTypes.getChunkRenderType(minecraft.level.getBlockState(hit.getBlockPos())).sortOnUpload() != translucent) return false;
        return NeoForge.EVENT_BUS.post(new RenderHighlightEvent.Block(renderer, camera, hit, minecraft.getDeltaTracker(), pose, buffers)).isCanceled();
    }
}
