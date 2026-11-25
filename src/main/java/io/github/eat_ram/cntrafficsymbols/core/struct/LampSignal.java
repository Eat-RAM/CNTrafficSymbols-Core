package io.github.eat_ram.cntrafficsymbols.core.struct;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.util.StringIdentifiable;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Range;

public enum LampSignal implements StringIdentifiable {
    OFF("off", 0, 0x1a1a1a),
    RED("red", 1, 0xff2200),
    YELLOW("yellow", 2, 0xffaa00),
    GREEN("green", 3, 0x00e04b),
    GREEN_FLASHING("green_flashing", 4, 0x00e04b),
    YELLOW_FLASHING("yellow_flashing", 5, 0xffaa00);

    public static final Codec<LampSignal> CODEC =
    StringIdentifiable.createCodec(LampSignal::values);
    public static final PacketCodec<ByteBuf, LampSignal> PACKET_CODEC =
    PacketCodecs.indexed(LampSignal::byID, s -> s.id);

    public final @NotNull String str;
    public final @Range(from = 0, to = 5) int id;
    public final int rgb;

    LampSignal(@NotNull String n, @Range(from = 0, to = 5) int i, int rgb) {
        this.str = n;
        this.id = i;
        this.rgb = rgb;
    }

    @Override
    @Contract(pure = true)
    public @NotNull String asString() {
        return this.str;
    }

    @Contract(pure = true)
    public boolean isFlashing() {
        return this == GREEN_FLASHING || this == YELLOW_FLASHING;
    }

    @Contract(pure = true)
    public boolean isLit() {
        return this != OFF;
    }

    private static final LampSignal[] VARS =
    {OFF, RED, YELLOW, GREEN, GREEN_FLASHING, YELLOW_FLASHING};

    @Contract(pure = true)
    public static LampSignal byID(int id) {
        return VARS[id];
    }
}
