package io.github.eat_ram.cntrafficsymbols.core.traffic;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.eat_ram.cntrafficsymbols.core.helper.CodecHelper;
import io.github.eat_ram.cntrafficsymbols.core.struct.LampSignal;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.util.math.BlockPos;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

public class StageState {
    public static final Codec<StageState> CODEC =
    RecordCodecBuilder.create(instance -> instance.group(
        Codec.INT.fieldOf("duration_ticks")
        .forGetter(StageState::getDurationTicks),
        Codec.FLOAT.fieldOf("instant_norm")
        .forGetter(StageState::getInstantNormalized),
        CodecHelper.mapListCodec(
            "pos", BlockPos.CODEC, "signals", LampSignal.CODEC.listOf()
        ).fieldOf("signals").forGetter(StageState::getSignalsMap)
    ).apply(instance, StageState::new));

    public static final PacketCodec<ByteBuf, StageState> PACKET_CODEC =
    PacketCodec.of(StageState::write, StageState::read);

    @Contract("_ -> new")
    private static StageState read(ByteBuf buf) {
        int duration = PacketCodecs.VAR_INT.decode(buf);
        float instant = PacketCodecs.FLOAT.decode(buf);
        int size = buf.readInt();
        Map<BlockPos, List<LampSignal>> map = new HashMap<>(size);
        for (int i = 0; i < size; i++) {
            BlockPos pos = BlockPos.PACKET_CODEC.decode(buf);
            int sigSize = buf.readUnsignedByte();
            List<LampSignal> sigs = new ArrayList<>(sigSize);
            for (int j = 0; j < sigSize; j++) {
                sigs.add(LampSignal.PACKET_CODEC.decode(buf));
            }
            map.put(pos, sigs);
        }
        return new StageState(duration, instant, map);
    }

    private int durationTicks;
    private float instantNormalized;
    private final Map<BlockPos, List<LampSignal>> lightSignals;

    public StageState(int durationTicks, float instantNormalized, @NotNull Map<
        ? extends BlockPos, ? extends List<LampSignal>
    > lightSignals) {
        this.durationTicks = Math.max(1, durationTicks);
        this.instantNormalized = Math.max(0f, Math.min(1f, instantNormalized));
        this.lightSignals = new HashMap<>(lightSignals);
    }

    public StageState(int durationTicks, float instantNormalized) {
        this(durationTicks, instantNormalized, Collections.emptyMap());
    }

    public int getDurationTicks() {
        return this.durationTicks;
    }

    public void setDurationTicks(int ticks) {
        this.durationTicks = Math.max(1, ticks);
    }

    public float getInstantNormalized() {
        return this.instantNormalized;
    }

    public void setInstantNormalized(float instant) {
        this.instantNormalized = Math.max(0f, Math.min(1f, instant));
    }

    public boolean containsLight(@NotNull BlockPos pos) {
        return this.lightSignals.containsKey(pos);
    }

    public @NotNull Set<BlockPos> getLightPositions() {
        return new HashSet<>(this.lightSignals.keySet());
    }

    @Contract("-> new")
    public @NotNull StageState copy() {
        Map<BlockPos, List<LampSignal>> copyMap =
        new HashMap<>(this.lightSignals.size());
        for (Map.Entry<BlockPos, List<LampSignal>> e :
             this.lightSignals.entrySet()) {
            copyMap.put(e.getKey(), new ArrayList<>(e.getValue()));
        }
        return new StageState(
            this.durationTicks, this.instantNormalized, copyMap
        );
    }

    public @NotNull Map<BlockPos, List<LampSignal>> getSignalsMap() {
        Map<BlockPos, List<LampSignal>> copy =
        new HashMap<>(this.lightSignals.size());
        for (Map.Entry<BlockPos, List<LampSignal>> e :
             this.lightSignals.entrySet()) {
            copy.put(e.getKey(), new ArrayList<>(e.getValue()));
        }
        return copy;
    }

    public @NotNull List<LampSignal>
    getSignals(@NotNull BlockPos pos, int unitCount) {
        List<LampSignal> list = this.lightSignals.get(pos);
        if (list == null || list.isEmpty()) {
            List<LampSignal> def = new ArrayList<>(unitCount);
            for (int i = 0; i < unitCount; i++) {
                def.add(i == 0 ? LampSignal.RED : LampSignal.OFF);
            }
            return def;
        }
        return new ArrayList<>(list);
    }

    public @NotNull LampSignal
    getSignal(@NotNull BlockPos pos, int unitIndex, int unitCount) {
        List<LampSignal> list = this.getSignals(pos, unitCount);
        return (unitIndex < 0 || unitIndex >= list.size()) ? LampSignal.OFF :
               list.get(unitIndex);
    }

    public void
    setSignals(@NotNull BlockPos pos, @NotNull List<LampSignal> signals) {
        this.lightSignals.put(pos, new ArrayList<>(signals));
    }

    public void setSignal(
        @NotNull BlockPos pos, int unitIndex, @NotNull LampSignal signal,
        int unitCount
    ) {
        List<LampSignal> list =
        new ArrayList<>(this.getSignals(pos, unitCount));
        while (list.size() < unitCount) {
            list.add(LampSignal.OFF);
        }
        if (unitIndex >= 0 && unitIndex < list.size()) {
            list.set(unitIndex, signal);
        }
        this.lightSignals.put(pos, list);
    }

    public void removePos(@NotNull BlockPos pos) {
        this.lightSignals.remove(pos);
    }

    private void write(ByteBuf buf) {
        PacketCodecs.VAR_INT.encode(buf, this.durationTicks);
        PacketCodecs.FLOAT.encode(buf, this.instantNormalized);
        buf.writeInt(this.lightSignals.size());
        for (Map.Entry<BlockPos, List<LampSignal>> e :
            this.lightSignals.entrySet()) {
            BlockPos.PACKET_CODEC.encode(buf, e.getKey());
            List<LampSignal> sigs = e.getValue();
            buf.writeByte(sigs.size());
            for (LampSignal s : sigs) {
                LampSignal.PACKET_CODEC.encode(buf, s);
            }
        }
    }

    @Override
    @Contract(value = "null -> false", pure = true)
    public boolean equals(Object o) {
        return this == o || (
            o instanceof StageState that &&
            this.durationTicks == that.durationTicks &&
            Float.compare(this.instantNormalized, that.instantNormalized) == 0
            && Objects.equals(this.lightSignals, that.lightSignals)
        );
    }

    @Override
    public int hashCode() {
        return Objects.hash(
            this.durationTicks, this.instantNormalized, this.lightSignals
        );
    }
}
