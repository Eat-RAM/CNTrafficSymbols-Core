package io.github.eat_ram.cntrafficsymbols.core.network;

import java.util.UUID;

import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.NotNull;

public record RemoveTrafficLightGroupPayload(@NotNull UUID groupId) {
    public static final Identifier ID =
    new Identifier("cntrafficsymbols_core", "remove_traffic_light_group");

    public RemoveTrafficLightGroupPayload(@NotNull PacketByteBuf buf) {
        this(buf.readUuid());
    }

    public void write(@NotNull PacketByteBuf buf) {
        buf.writeUuid(this.groupId);
    }

    public @NotNull PacketByteBuf toBuffer() {
        PacketByteBuf buf = PacketByteBufs.create();
        this.write(buf);
        return buf;
    }
}
