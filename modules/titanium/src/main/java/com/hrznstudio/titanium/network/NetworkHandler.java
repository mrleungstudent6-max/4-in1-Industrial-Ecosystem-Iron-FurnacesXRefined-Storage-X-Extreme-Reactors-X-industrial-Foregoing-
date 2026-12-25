/*
 * This file is part of Titanium
 * Copyright (C) 2026, Horizon Studio <contact@hrznstudio.com>.
 *
 * This code is licensed under GNU Lesser General Public License v3.0, the full license text can be found in LICENSE.txt
 */

// Modified for Industrial Nexus (2026-12): ported to Minecraft 1.21.8.
package com.hrznstudio.titanium.network;

import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

public class NetworkHandler {
    private final String namespace;
    private final Map<Class<? extends Message>, ResourceLocation> ids = new HashMap<>();
    private final List<Consumer<PayloadRegistrar>> registrar = new ArrayList<>();
    private int i;

    public NetworkHandler(String modid) {
        i = 0;
        namespace = modid;
        ModList.get().getModContainerById(modid).orElseThrow()
            .getEventBus().addListener((final RegisterPayloadHandlersEvent event) -> {
                final var reg = event.registrar(modid)
                    .versioned(String.valueOf(i));
                registrar.forEach(c -> c.accept(reg));
            });
    }

    public <REQ extends Message> void registerMessage(String name, Class<REQ> message) {
        i++;
        final ResourceLocation id = ResourceLocation.fromNamespaceAndPath(namespace, name);
        ids.put(message, id);
        final CustomPacketPayload.Type<MessageWrapper> type = new CustomPacketPayload.Type<>(id);
        final StreamCodec<net.minecraft.network.RegistryFriendlyByteBuf, MessageWrapper> codec = StreamCodec.of((buffer, payload) -> {
                payload.message.toBytes(buffer);
            }, buffer -> {
                try {
                    REQ req = message.getConstructor().newInstance();
                    req.fromBytes(buffer);
                    return new MessageWrapper(id, req);
                } catch (InstantiationException | InvocationTargetException | NoSuchMethodException | IllegalAccessException e) {
                    throw new RuntimeException(e);
                }
            });
        registrar.add(reg -> {
            try {
                reg.playBidirectional(type, codec, (payload, context) -> payload.message.handleServerMessage(context),
                    (payload, context) -> payload.message.handleClientMessage(context));
            } catch (NoSuchMethodError e) { // The NeoForge for Minecraft 1.21.6 has one handler for both sides.
                reg.playBidirectional(type, codec, (payload, context) -> {
                    if (context.flow().isServerbound()) payload.message.handleServerMessage(context);
                    else payload.message.handleClientMessage(context);
                });
            }
        });
    }

    public void sendToServer(Message message) {
        ClientPacketDistributor.sendToServer(wrap(message));
    }

    public CustomPacketPayload wrap(Message message) {
        return new MessageWrapper(ids.get(message.getClass()), message);
    }

    public void sendToNearby(Level world, BlockPos pos, int distance, Message message) {
        if (world instanceof ServerLevel serverLevel) {
            var centre = pos.getCenter();
            PacketDistributor.sendToPlayersNear(serverLevel, null, centre.x, centre.y, centre.z, distance, wrap(message));
        }
    }

    public record MessageWrapper(ResourceLocation id, Message message) implements CustomPacketPayload {

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return new CustomPacketPayload.Type<>(id);
        }
    }

    public void sendTo(Message message, ServerPlayer player) {
        player.connection.send(wrap(message));
    }
}
