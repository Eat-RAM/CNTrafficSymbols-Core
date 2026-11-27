package io.github.eat_ram.cntrafficsymbols.core;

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
       .ServerEntityWorldChangeEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;

public class Main implements ModInitializer {
    @Override
    public void onInitialize() {
        ServerPlayNetworking
        .registerGlobalReceiver(UpdateTrafficLightGroupPayload.ID, (
            server, player, handler, buf, responseSender
        ) -> {  UpdateTrafficLightGroupPayload payload =
                new UpdateTrafficLightGroupPayload(buf); server.execute(() -> {
            TrafficLightGroup group = payload.group();
            ServerWorld world = player.getServerWorld();
            TrafficLightGroupManager.get(world).addOrUpdateGroup(group);
            if (group.getLights().isEmpty()) {
                RemoveTrafficLightGroupPayload rem =
                new RemoveTrafficLightGroupPayload(group.id);
                for (ServerPlayerEntity p : world.getPlayers()) {
                    ServerPlayNetworking.send(
                        p, RemoveTrafficLightGroupPayload.ID, rem.toBuffer()
                    );
                }
            } else {
                SyncTrafficLightGroupPayload sync =
                new SyncTrafficLightGroupPayload(group);
                for (ServerPlayerEntity p : world.getPlayers()) {
                    ServerPlayNetworking
                    .send(p, SyncTrafficLightGroupPayload.ID, sync.toBuffer());
                }
            }
        });});

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            ServerPlayerEntity player = handler.getPlayer();
            for (TrafficLightGroup g : TrafficLightGroupManager.get(
                player.getServerWorld()
            ).getAllGroups()) {
                ServerPlayNetworking.send(
                    player, SyncTrafficLightGroupPayload.ID,
                    new SyncTrafficLightGroupPayload(g).toBuffer()
                );
            }
        });

        ServerEntityWorldChangeEvents.AFTER_PLAYER_CHANGE_WORLD
        .register((player, origin, destination) -> {
            for (TrafficLightGroup g : TrafficLightGroupManager.get(
                destination
            ).getAllGroups()) {
                ServerPlayNetworking.send(
                    player, SyncTrafficLightGroupPayload.ID,
                    new SyncTrafficLightGroupPayload(g).toBuffer()
                );
            }
        });
    }
}
