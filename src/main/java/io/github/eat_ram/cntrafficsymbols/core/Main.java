package io.github.eat_ram.cntrafficsymbols.core;

import io.github.eat_ram.cntrafficsymbols.core.network
       .ClearTrafficLightCachePayload;
import io.github.eat_ram.cntrafficsymbols.core.network
       .OpenTrafficLightConfigPayload;
import io.github.eat_ram.cntrafficsymbols.core.network
       .RemoveTrafficLightGroupPayload;
import io.github.eat_ram.cntrafficsymbols.core.network
       .SyncTrafficLightGroupPayload;
import io.github.eat_ram.cntrafficsymbols.core.network
       .UpdateTrafficLightGroupPayload;
import io.github.eat_ram.cntrafficsymbols.core.traffic.TrafficLightGroup;
import io.github.eat_ram.cntrafficsymbols.core.traffic
       .TrafficLightGroupManager;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1
       .ServerEntityLevelChangeEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;

public class Main implements ModInitializer {
    @Override
    public void onInitialize() {
        PayloadTypeRegistry.clientboundPlay().register(
            OpenTrafficLightConfigPayload.ID,
            OpenTrafficLightConfigPayload.CODEC
        );
        PayloadTypeRegistry.clientboundPlay().register(
            SyncTrafficLightGroupPayload.ID,
            SyncTrafficLightGroupPayload.CODEC
        );
        PayloadTypeRegistry.clientboundPlay().register(
            RemoveTrafficLightGroupPayload.ID,
            RemoveTrafficLightGroupPayload.CODEC
        );
        PayloadTypeRegistry.clientboundPlay().register(
            ClearTrafficLightCachePayload.ID,
            ClearTrafficLightCachePayload.CODEC
        );
        PayloadTypeRegistry.serverboundPlay().register(
            UpdateTrafficLightGroupPayload.ID,
            UpdateTrafficLightGroupPayload.CODEC
        );

        ServerPlayNetworking
        .registerGlobalReceiver(UpdateTrafficLightGroupPayload.ID,
                                (payload, context) -> {
            TrafficLightGroup group = payload.group();
            ServerWorld world = context.player().getEntityWorld();
            TrafficLightGroupManager.get(world).addOrUpdateGroup(group);
            if (group.getLights().isEmpty()) {
                RemoveTrafficLightGroupPayload rem =
                new RemoveTrafficLightGroupPayload(group.id);
                for (ServerPlayerEntity p : world.getPlayers()) {
                    ServerPlayNetworking.send(p, rem);
                }
            } else {
                SyncTrafficLightGroupPayload sync =
                new SyncTrafficLightGroupPayload(group);
                for (ServerPlayerEntity p : world.getPlayers()) {
                    ServerPlayNetworking.send(p, sync);
                }
            }
        });

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            ServerPlayerEntity player = handler.getPlayer();
            for (TrafficLightGroup g : TrafficLightGroupManager.get(
                player.getEntityWorld()
            ).getAllGroups()) {
                ServerPlayNetworking
                .send(player, new SyncTrafficLightGroupPayload(g));
            }
        });

        ServerEntityLevelChangeEvents.AFTER_PLAYER_CHANGE_LEVEL
        .register((player, origin, destination) -> {
            ServerPlayNetworking
            .send(player, ClearTrafficLightCachePayload.INSTANCE);
            for (TrafficLightGroup g :
                 TrafficLightGroupManager.get(destination).getAllGroups()) {
                ServerPlayNetworking
                .send(player, new SyncTrafficLightGroupPayload(g));
            }
        });
    }
}
