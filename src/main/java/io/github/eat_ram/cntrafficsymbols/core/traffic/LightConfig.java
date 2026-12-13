package io.github.eat_ram.cntrafficsymbols.core.traffic;

import java.util.Collection;
import java.util.Objects;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import it.unimi.dsi.fastutil.bytes.ByteArrayList;
import it.unimi.dsi.fastutil.bytes.ByteImmutableList;
import it.unimi.dsi.fastutil.bytes.ByteList;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

public class LightConfig {
    public static final Codec<LightConfig> CODEC =
    RecordCodecBuilder.create(instance -> instance.group(
        Codec.INT.fieldOf("unit_count").forGetter(c -> c.unitCount),
        Codec.BYTE.listOf().fieldOf("patterns")
        .forGetter(LightConfig::getPatterns)
    ).apply(instance, LightConfig::new));

    public static final PacketCodec<ByteBuf, LightConfig> PACKET_CODEC =
    PacketCodec.of(LightConfig::write, LightConfig::read);

    public final int unitCount;
    private final @NotNull ByteList patterns;

    public LightConfig(int unitCount) {
        this(unitCount, ByteList.of());
    }

    public LightConfig(
        int unitCount, @NotNull Collection<? extends Byte> patterns
    ) {
        this.unitCount = unitCount;
        ByteList list = new ByteArrayList(patterns);
        while (list.size() < unitCount) {
            list.add((byte)0);
        }
        if (list.size() > unitCount) {
            list = new ByteArrayList(list.subList(0, unitCount));
        }
        this.patterns = list;
    }

    public int getUnitCount() {
        return this.unitCount;
    }

    public @NotNull ByteList getPatterns() {
        return new ByteImmutableList(this.patterns);
    }

    public byte getPattern(int index) {
        return (index < 0 || index >= this.patterns.size()) ?
               (byte)0 : this.patterns.getByte(index);
    }

    public void setPattern(int index, byte pattern) {
        if (index >= 0 && index < this.patterns.size()) {
            this.patterns.set(index, pattern);
        }
    }

    private void write(ByteBuf buf) {
        PacketCodecs.VAR_INT.encode(buf, this.unitCount);
        buf.writeByte(this.patterns.size());
        for (byte p : this.patterns) {
            buf.writeByte(p);
        }
    }

    private static LightConfig read(ByteBuf buf) {
        int count = PacketCodecs.VAR_INT.decode(buf);
        int size = buf.readUnsignedByte();
        ByteList list = new ByteArrayList(size);
        for (int i = 0; i < size; i++) {
            list.add(buf.readByte());
        }
        return new LightConfig(count, list);
    }

    @Override
    @Contract(value = "null -> false", pure = true)
    public boolean equals(Object o) {
        return this == o || (
            o instanceof LightConfig that &&
            this.unitCount == that.unitCount &&
            Objects.equals(this.patterns, that.patterns)
        );
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.unitCount, this.patterns);
    }
}
