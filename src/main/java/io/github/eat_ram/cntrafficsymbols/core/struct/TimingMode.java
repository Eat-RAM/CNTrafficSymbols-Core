package io.github.eat_ram.cntrafficsymbols.core.struct;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.util.StringIdentifiable;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Range;

public enum TimingMode implements StringIdentifiable {
    TIME_INTERVAL("time_interval", 0),
    RELATIVE_ABSOLUTE_INSTANT("relative_absolute_instant", 1);

    public static final Codec<TimingMode> CODEC =
    StringIdentifiable.createCodec(TimingMode::values);
    public static final PacketCodec<ByteBuf, TimingMode> PACKET_CODEC =
    PacketCodecs.indexed(TimingMode::byID, m -> m.id);

    public final @NotNull String str;
    public final @Range(from = 0, to = 1) int id;

    TimingMode(@NotNull String n, @Range(from = 0, to = 1) int i) {
        this.str = n;
        this.id = i;
    }

    @Override
    @Contract(pure = true)
    public @NotNull String asString() {
        return this.str;
    }

    private static final TimingMode[] VARS =
    {TIME_INTERVAL, RELATIVE_ABSOLUTE_INSTANT};

    @Contract(pure = true)
    public static TimingMode byID(int id) {
        return VARS[id];
    }
}
