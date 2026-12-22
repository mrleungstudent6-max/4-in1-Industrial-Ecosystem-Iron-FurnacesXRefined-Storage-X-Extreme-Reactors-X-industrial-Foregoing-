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
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.phys.BlockHitResult;

import java.util.ArrayList;
import java.util.List;

public final class ClientHooks {
    private static List<AvatarRenderStateModifier> avatars;
    private static List<CustomBlockOutlineRenderer> outlines = List.of();

    private ClientHooks() {}

    /** What the layer itself adds to the client. */
    public static void registerContent() {
        net.minecraft.core.Registry.register(net.minecraft.client.core.registries.BuiltInClientRegistries.ITEM_TINT_SOURCE_TYPE, net.minecraft.resources.Identifier.fromNamespaceAndPath("industrialnexus", "fluid_contents"), FluidContentsTint.CODEC);
    }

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
    public static boolean submitOutline(PoseStack pose, SubmitNodeCollector collector, LevelRenderState state) {
        boolean cancel = false;
        for (CustomBlockOutlineRenderer renderer : outlines) cancel |= renderer.render(state.blockOutlineRenderState, collector, pose, state);
        return cancel;
    }
}
