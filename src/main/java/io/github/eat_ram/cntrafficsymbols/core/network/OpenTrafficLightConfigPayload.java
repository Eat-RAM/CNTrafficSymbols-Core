package io.github.eat_ram.cntrafficsymbols.core.network;

import io.github.eat_ram.cntrafficsymbols.core.traffic.TrafficLightGroup;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

public record OpenTrafficLightConfigPayload(
    @NotNull TrafficLightGroup group, @NotNull BlockPos initialPos
) implements CustomPayload {
    public static final CustomPayload.Id<OpenTrafficLightConfigPayload> ID =
    new CustomPayload.Id<>(
        Identifier.of("cntrafficsymbols_core", "open_traffic_light_config")
    );

    public static final PacketCodec<ByteBuf, OpenTrafficLightConfigPayload>
    CODEC = PacketCodec.tuple(
        TrafficLightGroup.PACKET_CODEC, OpenTrafficLightConfigPayload::group,
        BlockPos.PACKET_CODEC, OpenTrafficLightConfigPayload::initialPos,
        OpenTrafficLightConfigPayload::new
    );

    @Override
    @Contract(pure = true)
    public @NotNull Id<? extends CustomPayload> getId() {
        return ID;
    }
}
