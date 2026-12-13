package io.github.eat_ram.cntrafficsymbols.core.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

public enum ClearTrafficLightCachePayload implements CustomPayload {
    INSTANCE;

    public static final CustomPayload.Id<ClearTrafficLightCachePayload> ID =
    new CustomPayload.Id<>(
        Identifier.of("cntrafficsymbols_core", "clear_traffic_light_cache")
    );
    public static final PacketCodec<ByteBuf, ClearTrafficLightCachePayload>
    CODEC = PacketCodec.unit(INSTANCE);

    @Override
    @Contract(pure = true)
    public @NotNull Id<? extends CustomPayload> getId() {
        return ID;
    }
}
