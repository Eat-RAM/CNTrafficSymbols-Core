package io.github.eat_ram.cntrafficsymbols.core.network;

import io.github.eat_ram.cntrafficsymbols.core.traffic.TrafficLightGroup;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.NotNull;

public record UpdateTrafficLightGroupPayload(
    @NotNull TrafficLightGroup group
) {
    public static final Identifier ID =
    new Identifier("cntrafficsymbols_core", "update_traffic_light_group");

    public UpdateTrafficLightGroupPayload(@NotNull PacketByteBuf buf) {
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
