package io.github.eat_ram.cntrafficsymbols.core.network;

import io.github.eat_ram.cntrafficsymbols.core.traffic.TrafficLightGroup;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.NotNull;

public record SyncTrafficLightGroupPayload(@NotNull TrafficLightGroup group) {
    public static final Identifier ID =
    new Identifier("cntrafficsymbols_core", "sync_traffic_light_group");

    public SyncTrafficLightGroupPayload(@NotNull PacketByteBuf buf) {
        this(TrafficLightGroup.read(buf));
    }

    public void write(@NotNull PacketByteBuf buf) {
        this.group.write(buf);
    }

    public @NotNull PacketByteBuf toBuffer() {
        PacketByteBuf buf = PacketByteBufs.create();
        this.write(buf);
        return buf;
    }
}
