package io.github.eat_ram.cntrafficsymbols.core.client;

import io.github.eat_ram.cntrafficsymbols.core.client.screen
       .TrafficLightConfigScreen;
import io.github.eat_ram.cntrafficsymbols.core.network
       .ClearTrafficLightCachePayload;
import io.github.eat_ram.cntrafficsymbols.core.network
       .OpenTrafficLightConfigPayload;
import io.github.eat_ram.cntrafficsymbols.core.network
       .RemoveTrafficLightGroupPayload;
import io.github.eat_ram.cntrafficsymbols.core.network
       .SyncTrafficLightGroupPayload;
import io.github.eat_ram.cntrafficsymbols.core.traffic.ClientTrafficLightCache;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1
       .ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

public class MainClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientPlayNetworking
        .registerGlobalReceiver(SyncTrafficLightGroupPayload.ID, (
            payload, context
        ) -> context.client().execute(
            () -> ClientTrafficLightCache.updateGroup(payload.group())
        ));
        ClientPlayNetworking
        .registerGlobalReceiver(RemoveTrafficLightGroupPayload.ID, (
            payload, context
        ) -> context.client().execute(
            () -> ClientTrafficLightCache.removeGroup(payload.groupId())
        ));
        ClientPlayNetworking
        .registerGlobalReceiver(OpenTrafficLightConfigPayload.ID, (
            payload, context
        ) -> context.client().execute(() -> {
            ClientTrafficLightCache.updateGroup(payload.group());
            context.client().guiManager.setScreen(new TrafficLightConfigScreen(
                payload.group(), payload.initialPos()
            ));
        }));
        ClientPlayNetworking
        .registerGlobalReceiver(ClearTrafficLightCachePayload.ID, (
            payload, context
        ) -> context.client().execute(ClientTrafficLightCache::clear));
        ClientPlayConnectionEvents.DISCONNECT
        .register((handler, client) -> ClientTrafficLightCache.clear());
    }
}
