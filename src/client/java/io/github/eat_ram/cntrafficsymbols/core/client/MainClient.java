package io.github.eat_ram.cntrafficsymbols.core.client;

import io.github.eat_ram.cntrafficsymbols.core.client.screen
       .TrafficLightConfigScreen;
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
            client, handler, buf, responseSender
        ) -> {  SyncTrafficLightGroupPayload payload =
                new SyncTrafficLightGroupPayload(buf); client.execute(() -> {
            ClientTrafficLightCache.updateGroup(payload.group());
        });});
        ClientPlayNetworking
        .registerGlobalReceiver(RemoveTrafficLightGroupPayload.ID, (
            client, handler, buf, responseSender
        ) -> {  RemoveTrafficLightGroupPayload payload =
                new RemoveTrafficLightGroupPayload(buf); client.execute(() -> {
            ClientTrafficLightCache.removeGroup(payload.groupId());
        });});
        ClientPlayNetworking
        .registerGlobalReceiver(OpenTrafficLightConfigPayload.ID, (
            client, handler, buf, responseSender
        ) -> {  OpenTrafficLightConfigPayload payload =
                new OpenTrafficLightConfigPayload(buf); client.execute(() -> {
            ClientTrafficLightCache.updateGroup(payload.group());
            client.setScreen(new TrafficLightConfigScreen(
                payload.group(), payload.initialPos()
            ));
        });});
        ClientPlayConnectionEvents.DISCONNECT
        .register((handler, client) -> ClientTrafficLightCache.clear());
    }
}
