// Written for Industrial Nexus (2026-12).
package industrialnexus.transfer.recipes;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeMap;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** Sends recipes to the clients, which Minecraft does no longer do and NeoForge for this version does not do either. */
public final class RecipeSync {
    private static final int PART = 200;
    private static final Set<RecipeType<?>> TYPES = ConcurrentHashMap.newKeySet();
    private static final List<RecipeHolder<?>> RECEIVED = new ArrayList<>();

    private RecipeSync() { }

    /** Asks for recipes of these types to be sent to the players of the event, once all mods have asked. */
    public static void send(OnDatapackSyncEvent event, RecipeType<?>... types) { TYPES.addAll(List.of(types)); }

    public static void init(IEventBus bus) {
        bus.addListener(RegisterPayloadHandlersEvent.class, event -> event.registrar("1").optional()
                .playToClient(RecipesPayload.TYPE, RecipesPayload.CODEC, (payload, context) -> receive(payload)));
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, OnDatapackSyncEvent.class, RecipeSync::sync);
    }

    private static void sync(OnDatapackSyncEvent event) {
        List<ServerPlayer> players = event.getRelevantPlayers().filter(player -> player.connection.hasChannel(RecipesPayload.TYPE)).toList();
        if (players.isEmpty()) return;
        List<RecipeHolder<?>> recipes = event.getPlayerList().getServer().getRecipeManager().getRecipes().stream()
                .filter(holder -> TYPES.contains(holder.value().getType())).<RecipeHolder<?>>map(holder -> holder).toList();
        int from = 0;
        do {
            int to = Math.min(from + PART, recipes.size());
            RecipesPayload part = new RecipesPayload(List.copyOf(recipes.subList(from, to)), to == recipes.size());
            for (ServerPlayer player : players) PacketDistributor.sendToPlayer(player, part);
            from = to;
        } while (from < recipes.size());
    }

    private static void receive(RecipesPayload payload) {
        RECEIVED.addAll(payload.recipes());
        if (!payload.last()) return;
        RecipeMap recipes = RecipeMap.create(RECEIVED);
        RECEIVED.clear();
        NeoForge.EVENT_BUS.post(new RecipesReceivedEvent(recipes));
    }
}
