package io.github.eat_ram.cntrafficsymbols.core.network;

import io.github.eat_ram.cntrafficsymbols.core.traffic.TrafficLightGroup;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import org.jetbrains.annotations.NotNull;

public record OpenTrafficLightConfigPayload(
    @NotNull TrafficLightGroup group, @NotNull BlockPos initialPos
) {
    public static final Identifier ID =
    new Identifier("cntrafficsymbols_core", "open_traffic_light_config");

    public OpenTrafficLightConfigPayload(@NotNull PacketByteBuf buf) {
        this(TrafficLightGroup.read(buf), buf.readBlockPos());
    }

    public void write(@NotNull PacketByteBuf buf) {
        this.group.write(buf);
        buf.writeBlockPos(this.initialPos);
    }

    public @NotNull PacketByteBuf toBuffer() {
        PacketByteBuf buf = PacketByteBufs.create();
        this.write(buf);
        return buf;
    }
}
