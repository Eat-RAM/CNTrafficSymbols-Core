package io.github.eat_ram.cntrafficsymbols.core.network;

import io.github.eat_ram.cntrafficsymbols.core.traffic.TrafficLightGroup;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

public record SyncTrafficLightGroupPayload(@NotNull TrafficLightGroup group)
implements CustomPayload {
    public static final CustomPayload.Id<SyncTrafficLightGroupPayload> ID =
    new CustomPayload.Id<>(
        Identifier.of("cntrafficsymbols_core", "sync_traffic_light_group")
    );

    public static final PacketCodec<ByteBuf, SyncTrafficLightGroupPayload>
    CODEC = TrafficLightGroup.PACKET_CODEC.xmap(
        SyncTrafficLightGroupPayload::new, SyncTrafficLightGroupPayload::group
    );

    @Override
    @Contract(pure = true)
    public @NotNull Id<? extends CustomPayload> getId() {
        return ID;
    }
}
