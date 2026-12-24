package industrialnexus.neo.ext.client;

import com.mojang.blaze3d.vertex.PoseStack;
import industrialnexus.neo.fml.ModLoader;
import industrialnexus.neo.neoforge.client.CustomBlockOutlineRenderer;
import industrialnexus.neo.neoforge.client.event.ExtractBlockOutlineRenderStateEvent;
import industrialnexus.neo.neoforge.client.renderstate.AvatarRenderStateModifier;
import industrialnexus.neo.neoforge.client.renderstate.RegisterRenderStateModifiersEvent;
import industrialnexus.neo.neoforge.common.NeoForge;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.ClientAvatarEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.phys.BlockHitResult;

import java.util.ArrayList;
import java.util.List;

public final class ClientHooks {
    private static List<AvatarRenderStateModifier> avatars;
    private static List<CustomBlockOutlineRenderer> outlines = List.of();

    /** How fluids look and act on the camera. Of these only what their models say is used. */
    public static final java.util.Map<industrialnexus.neo.neoforge.fluids.FluidType, industrialnexus.neo.neoforge.client.extensions.common.IClientFluidTypeExtensions> FLUID_TYPES = new java.util.concurrent.ConcurrentHashMap<>();

    private ClientHooks() {}

    /** Screens, which can only be named once the menus are there. */
    public static void registerScreens() { ModLoader.post(new industrialnexus.neo.neoforge.client.event.RegisterMenuScreensEvent(net.minecraft.client.gui.screens.MenuScreens.SCREENS)); }

    /** What the layer itself adds to the client. */
    public static void registerContent() {
        net.minecraft.client.color.item.ItemTintSources.ID_MAPPER.put(net.minecraft.resources.Identifier.fromNamespaceAndPath("industrialnexus", "fluid_contents"), FluidContentsTint.CODEC);
        ModLoader.post(new industrialnexus.neo.neoforge.client.event.RegisterColorHandlersEvent.ItemTintSources(net.minecraft.client.color.item.ItemTintSources.ID_MAPPER));
        ModLoader.post(new industrialnexus.neo.neoforge.client.event.RegisterItemModelsEvent(net.minecraft.client.renderer.item.ItemModels.ID_MAPPER));
        ModLoader.post(new industrialnexus.neo.neoforge.client.event.RegisterConditionalItemModelPropertyEvent(net.minecraft.client.renderer.item.properties.conditional.ConditionalItemModelProperties.ID_MAPPER));
        ModLoader.post(new industrialnexus.neo.neoforge.client.event.RegisterRangeSelectItemModelPropertyEvent(net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperties.ID_MAPPER));
        ModLoader.post(new industrialnexus.neo.neoforge.client.event.RegisterSelectItemModelPropertyEvent(net.minecraft.client.renderer.item.properties.select.SelectItemModelProperties.ID_MAPPER));
    }

    public static void registerFluidModels(java.util.function.BiConsumer<net.minecraft.world.level.material.Fluid, net.minecraft.client.renderer.block.FluidModel.Unbaked> to) {
        to.accept(industrialnexus.neo.neoforge.common.NeoForgeMod.MILK.get(), new net.minecraft.client.renderer.block.FluidModel.Unbaked(milk("still"), milk("flowing"), null, null));
    }

    /** The tint of a fluid's model as something that also knows the colour of a stack. Vanilla's water has its colour from the biome. */
    public static industrialnexus.neo.neoforge.client.fluid.@org.jspecify.annotations.Nullable FluidTintSource fluidTint(net.minecraft.client.renderer.block.FluidModel model) {
        var source = model.tintSource();
        if (source == null || source instanceof industrialnexus.neo.neoforge.client.fluid.FluidTintSource) return (industrialnexus.neo.neoforge.client.fluid.FluidTintSource) source;
        var water = net.minecraft.client.Minecraft.getInstance().getModelManager().getFluidStateModelSet().get(net.minecraft.world.level.material.Fluids.WATER.defaultFluidState());
        return source == water.tintSource() ? industrialnexus.neo.neoforge.client.fluid.FluidTintSources.water() : industrialnexus.neo.neoforge.client.fluid.FluidTintSources.of(source);
    }

    private static net.minecraft.client.resources.model.sprite.Material milk(String name) { return new net.minecraft.client.resources.model.sprite.Material(net.minecraft.resources.Identifier.fromNamespaceAndPath("industrialnexus", "block/milk_" + name)); }

    public static net.minecraft.world.item.crafting.RecipeMap recipes(java.util.Collection<net.minecraft.world.item.crafting.RecipeHolder<?>> recipes) {
        var byType = com.google.common.collect.ImmutableMultimap.<net.minecraft.world.item.crafting.RecipeType<?>, net.minecraft.world.item.crafting.RecipeHolder<?>>builder();
        var byKey = new java.util.LinkedHashMap<net.minecraft.resources.ResourceKey<net.minecraft.world.item.crafting.Recipe<?>>, net.minecraft.world.item.crafting.RecipeHolder<?>>();
        for (var recipe : recipes) if (byKey.put(recipe.id(), recipe) == null) byType.put(recipe.value().getType(), recipe);
        return new net.minecraft.world.item.crafting.RecipeMap(byType.build(), byKey);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static void extract(Avatar avatar, AvatarRenderState state) {
        if (avatars == null) ModLoader.post(new RegisterRenderStateModifiersEvent(avatars = new ArrayList<>()));
        if (avatar instanceof ClientAvatarEntity) for (AvatarRenderStateModifier modifier : avatars) accept(modifier, avatar, state);
    }

    @SuppressWarnings("unchecked")
    private static <T extends Avatar & ClientAvatarEntity> void accept(AvatarRenderStateModifier modifier, Avatar avatar, AvatarRenderState state) { modifier.accept((T) avatar, state); }

    public static void extractOutline(Camera camera, LevelRenderState state) {
        outlines = List.of();
        Minecraft minecraft = Minecraft.getInstance();
        if (state.blockOutlineRenderState == null || minecraft.level == null || !(minecraft.hitResult instanceof BlockHitResult hit)) return;
        var event = NeoForge.EVENT_BUS.post(new ExtractBlockOutlineRenderStateEvent(minecraft.level, hit, camera, state.blockOutlineRenderState.isTranslucent(), state));
        if (event.isCanceled()) state.blockOutlineRenderState = null;
        else outlines = List.copyOf(event.getCustomRenderers());
    }

    /** @return true if vanilla should not draw its outline */
    public static boolean renderOutline(PoseStack pose, MultiBufferSource.BufferSource buffers, boolean translucent, LevelRenderState state) {
        boolean cancel = false;
        for (CustomBlockOutlineRenderer renderer : outlines) cancel |= renderer.render(state.blockOutlineRenderState, buffers, pose, translucent, state);
        return cancel;
    }
}
