package io.github.eat_ram.cntrafficsymbols.core.network;

import java.util.UUID;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
import net.minecraft.util.Uuids;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

public record RemoveTrafficLightGroupPayload(@NotNull UUID groupId)
implements CustomPayload {
    public static final CustomPayload.Id<RemoveTrafficLightGroupPayload> ID =
    new CustomPayload.Id<>(
        Identifier.of("cntrafficsymbols_core", "remove_traffic_light_group")
    );

    public static final PacketCodec<ByteBuf, RemoveTrafficLightGroupPayload>
    CODEC = Uuids.PACKET_CODEC.xmap(
        RemoveTrafficLightGroupPayload::new,
        RemoveTrafficLightGroupPayload::groupId
    );

    @Override
    @Contract(pure = true)
    public @NotNull Id<? extends CustomPayload> getId() {
        return ID;
    }
}
