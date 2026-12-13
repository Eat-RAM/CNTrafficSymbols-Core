package io.github.eat_ram.cntrafficsymbols.core.traffic;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.eat_ram.cntrafficsymbols.core.struct.LampSignal;
import io.github.eat_ram.cntrafficsymbols.core.struct.TimingMode;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.util.Uuids;
import net.minecraft.util.math.BlockPos;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import static io.github.eat_ram.cntrafficsymbols.core.helper.CodecHelper
              .mapListCodec;

public class TrafficLightGroup {
    public static final Codec<TrafficLightGroup> CODEC =
    RecordCodecBuilder.create(instance -> instance.group(
        Uuids.CODEC.fieldOf("id").forGetter(g -> g.id),
        Codec.STRING.fieldOf("name").forGetter(TrafficLightGroup::getName),
        TimingMode.CODEC.fieldOf("timing_mode")
        .forGetter(TrafficLightGroup::getTimingMode),
        Codec.INT.fieldOf("total_cycle_ticks")
        .forGetter(TrafficLightGroup::getTotalCycleTicks),
        Codec.BOOL.fieldOf("sync_day_night")
        .forGetter(g -> g.syncWithDayNight),
        Codec.INT.optionalFieldOf("red_countdown_threshold", 9)
        .forGetter(TrafficLightGroup::getRedCountdownThreshold),
        Codec.INT.optionalFieldOf("green_countdown_threshold", 9)
        .forGetter(TrafficLightGroup::getGreenCountdownThreshold),
        Codec.INT.optionalFieldOf("yellow_countdown_threshold", 0)
        .forGetter(TrafficLightGroup::getYellowCountdownThreshold),
        Codec.BOOL.fieldOf("red_countdown_yellow")
        .forGetter(g -> g.redCountdownYellow),
        Codec.BOOL.optionalFieldOf("extended_seconds", false)
        .forGetter(g -> g.extendedSeconds),
        StageState.CODEC.listOf().fieldOf("stages")
        .forGetter(TrafficLightGroup::getStages),
        mapListCodec("pos", BlockPos.CODEC, "config", LightConfig.CODEC)
        .fieldOf("lights").forGetter(TrafficLightGroup::getLights),
        mapListCodec("timer_pos", BlockPos.CODEC, "light_pos", BlockPos.CODEC)
        .fieldOf("countdown_bindings")
        .forGetter(TrafficLightGroup::getCountdownBindings)
    ).apply(instance, TrafficLightGroup::new));

    public static final PacketCodec<ByteBuf, TrafficLightGroup> PACKET_CODEC =
    PacketCodec.of(TrafficLightGroup::write, TrafficLightGroup::read);

    @Contract("_ -> new")
    private static @NotNull TrafficLightGroup read(ByteBuf buf) {
        UUID id = Uuids.PACKET_CODEC.decode(buf);
        String name = PacketCodecs.STRING.decode(buf);
        TimingMode mode = TimingMode.PACKET_CODEC.decode(buf);
        int cycle = PacketCodecs.VAR_INT.decode(buf);
        boolean syncWithDayNight = PacketCodecs.BOOLEAN.decode(buf);
        int redThreshold = PacketCodecs.VAR_INT.decode(buf);
        int greenThreshold = PacketCodecs.VAR_INT.decode(buf);
        int yellowThreshold = PacketCodecs.VAR_INT.decode(buf);
        boolean redYellow = PacketCodecs.BOOLEAN.decode(buf);
        boolean extendedSeconds = PacketCodecs.BOOLEAN.decode(buf);

        int stageCount = buf.readInt();
        List<StageState> stages = new ArrayList<>(stageCount);
        for (int i = 0; i < stageCount; i++) {
            stages.add(StageState.PACKET_CODEC.decode(buf));
        }

        int lightCount = buf.readInt();
        Map<BlockPos, LightConfig> lights = new HashMap<>(lightCount);
        for (int i = 0; i < lightCount; i++) {
            BlockPos pos = BlockPos.PACKET_CODEC.decode(buf);
            LightConfig cfg = LightConfig.PACKET_CODEC.decode(buf);
            lights.put(pos, cfg);
        }

        int bindingCount = buf.readInt();
        Map<BlockPos, BlockPos> cdb = new HashMap<>(bindingCount);
        for (int i = 0; i < bindingCount; i++) {
            BlockPos tPos = BlockPos.PACKET_CODEC.decode(buf);
            BlockPos lPos = BlockPos.PACKET_CODEC.decode(buf);
            cdb.put(tPos, lPos);
        }

        return new TrafficLightGroup(
            id, name, mode, cycle, syncWithDayNight, redThreshold,
            greenThreshold, yellowThreshold, redYellow, extendedSeconds,
            stages, lights, cdb
        );
    }

    @Contract("_, _, _, _ -> new")
    public static @NotNull TrafficLightGroup createDefault(
        @NotNull UUID id, @NotNull String name, @NotNull BlockPos firstPos,
        @NotNull LightConfig config
    ) {
        int unitCount = config.getUnitCount();
        Map<BlockPos, LightConfig> lights = new HashMap<>();
        lights.put(firstPos, config);

        List<StageState> stages = new ArrayList<>();
        int greenIdx = unitCount == 1 ? 0 : (unitCount == 2 ? 1 : 2);
        // Stage 0: Green (30s)
        StageState s0 = new StageState(600, 0f);
        s0.setSignal(firstPos, greenIdx, LampSignal.GREEN, unitCount);
        stages.add(s0);

        // Stage 1: Green Flashing (3s)
        StageState s1 = new StageState(60, 0.455f);
        s1.setSignal(firstPos, greenIdx, LampSignal.GREEN_FLASHING, unitCount);
        stages.add(s1);

        // Stage 2: Yellow (3s)
        StageState s2 = new StageState(60, 0.5f);
        if (unitCount == 3) {
            s2.setSignal(firstPos, 1, LampSignal.YELLOW, unitCount);
        } else {
            s2.setSignal(firstPos, 0, LampSignal.RED, unitCount);
        }
        stages.add(s2);

        // Stage 3: Red (30s)
        StageState s3 = new StageState(600, 0.545f);
        s3.setSignal(firstPos, 0, LampSignal.RED, unitCount);
        stages.add(s3);

        return new TrafficLightGroup(
            id, name, TimingMode.TIME_INTERVAL, 1320, false, 9, 9, 0, false,
            false, stages, lights, Collections.emptyMap()
        );
    }

    @Contract(value = "null, _ -> false; _, null -> false", pure = true)
    private static boolean isSameColor(LampSignal a, LampSignal b) {
        return (a == LampSignal.RED && b == LampSignal.RED) || (
            (a == LampSignal.GREEN || a == LampSignal.GREEN_FLASHING) &&
            (b == LampSignal.GREEN || b == LampSignal.GREEN_FLASHING)
        ) || ((a == LampSignal.YELLOW || a == LampSignal.YELLOW_FLASHING) &&
              (b == LampSignal.YELLOW || b == LampSignal.YELLOW_FLASHING));
    }

    public final @NotNull UUID id;
    private String name;
    private TimingMode timingMode;
    private int totalCycleTicks;
    public boolean syncWithDayNight;
    private int redCountdownThreshold;
    private int greenCountdownThreshold;
    private int yellowCountdownThreshold;
    public boolean redCountdownYellow;
    public boolean extendedSeconds;
    private final @NotNull List<StageState> stages;
    private final @NotNull Map<BlockPos, LightConfig> lights;
    private final @NotNull Map<BlockPos, BlockPos> countdownBindings;

    public TrafficLightGroup(
        @NotNull UUID id, @NotNull String name, @NotNull TimingMode timingMode,
        int totalCycleTicks, boolean syncWithDayNight,
        int redCountdownThreshold, int greenCountdownThreshold,
        int yellowCountdownThreshold, boolean redCountdownYellow,
        boolean extendedSeconds,
        @NotNull Collection<? extends StageState> stages,
        @NotNull Map<? extends BlockPos, ? extends LightConfig> lights,
        @NotNull Map<? extends BlockPos, ? extends BlockPos> countdownBindings
    ) {
        this.id = id;
        this.name = name;
        this.timingMode = timingMode;
        this.totalCycleTicks = Math.max(20, totalCycleTicks);
        this.syncWithDayNight = syncWithDayNight;
        this.redCountdownThreshold = Math.max(0, redCountdownThreshold);
        this.greenCountdownThreshold = Math.max(0, greenCountdownThreshold);
        this.yellowCountdownThreshold = Math.max(0, yellowCountdownThreshold);
        this.redCountdownYellow = redCountdownYellow;
        this.extendedSeconds = extendedSeconds;
        this.stages = new ArrayList<>(stages);
        this.lights = new HashMap<>(lights);
        this.countdownBindings = new HashMap<>(countdownBindings);
    }

    public @NotNull String getName() {
        return this.name;
    }

    public void setName(@NotNull String name) {
        this.name = name;
    }

    public @NotNull TimingMode getTimingMode() {
        return this.timingMode;
    }

    public void setTimingMode(@NotNull TimingMode timingMode) {
        this.timingMode = timingMode;
    }

    public int getTotalCycleTicks() {
        return this.totalCycleTicks;
    }

    public void setTotalCycleTicks(int ticks) {
        this.totalCycleTicks = Math.max(20, ticks);
    }

    public int getRedCountdownThreshold() {
        return this.redCountdownThreshold;
    }

    public void setRedCountdownThreshold(int threshold) {
        this.redCountdownThreshold = Math.max(0, threshold);
    }

    public int getGreenCountdownThreshold() {
        return this.greenCountdownThreshold;
    }

    public void setGreenCountdownThreshold(int threshold) {
        this.greenCountdownThreshold = Math.max(0, threshold);
    }

    public int getYellowCountdownThreshold() {
        return this.yellowCountdownThreshold;
    }

    public void setYellowCountdownThreshold(int threshold) {
        this.yellowCountdownThreshold = Math.max(0, threshold);
    }

    public @NotNull List<StageState> getStages() {
        return new ArrayList<>(this.stages);
    }

    public void addStage(int index, @NotNull StageState stage) {
        if (index < 0 || index > this.stages.size()) {
            this.stages.add(stage);
        } else {
            this.stages.add(index, stage);
        }
    }

    public void removeStage(int index) {
        if (index >= 0 && index < this.stages.size()) {
            this.stages.remove(index);
        }
    }

    public void swapStages(int indexA, int indexB) {
        int size = this.stages.size();
        if (indexA >= 0 && indexA < size && indexB >= 0 && indexB < size) {
            Collections.swap(this.stages, indexA, indexB);
        }
    }

    public @NotNull Map<BlockPos, LightConfig> getLights() {
        return new HashMap<>(this.lights);
    }

    public @NotNull Map<BlockPos, BlockPos> getCountdownBindings() {
        return new HashMap<>(this.countdownBindings);
    }

    public int calculateTotalCycle() {
        if (this.timingMode != TimingMode.TIME_INTERVAL) {
            return Math.max(20, this.totalCycleTicks);
        }
        int sum = 0;
        for (StageState s : this.stages) {
            sum += s.getDurationTicks();
        }
        return Math.max(20, sum);
    }

    public int getCurrentStageIndex(long effectiveTime) {
        int size = this.stages.size();
        if (size == 0) {
            return -1;
        }
        if (size == 1) {
            return 0;
        }
        int cycle = this.calculateTotalCycle();
        long progress = Math.floorMod(effectiveTime, (long)cycle);

        if (this.timingMode == TimingMode.TIME_INTERVAL) {
            long accum = 0;
            for (int i = 0; i < size; i++) {
                accum += this.stages.get(i).getDurationTicks();
                if (progress < accum) {
                    return i;
                }
            }
            return size - 1;
        }
        float norm = (float)progress / cycle;
        int bestIdx = 0;
        float maxNorm = -1f;
        for (int i = 0; i < size; i++) {
            float inst = this.stages.get(i).getInstantNormalized();
            if (inst <= norm && inst > maxNorm) {
                maxNorm = inst;
                bestIdx = i;
            }
        }
        if (maxNorm < 0f) {
            // Wrap around: current progress is before the first stage
            int lastIdx = 0;
            float highest = -1f;
            for (int i = 0; i < size; i++) {
                float inst = this.stages.get(i).getInstantNormalized();
                if (inst > highest) {
                    highest = inst;
                    lastIdx = i;
                }
            }
            return lastIdx;
        }
        return bestIdx;
    }

    public int getRemainingTicksInStage(long effectiveTime, int stageIdx) {
        int size = this.stages.size();
        if (stageIdx < 0 || stageIdx >= size) {
            return 0;
        }
        int cycle = this.calculateTotalCycle();
        long progress = Math.floorMod(effectiveTime, (long)cycle);

        if (this.timingMode == TimingMode.TIME_INTERVAL) {
            long endTick = 0;
            for (int i = 0; i <= stageIdx; i++) {
                endTick += this.stages.get(i).getDurationTicks();
            }
            return (int)Math.max(0, endTick - progress);
        }
        int nextIdx = (stageIdx + 1) % size;
        float nextNorm = this.stages.get(nextIdx).getInstantNormalized();
        float curNorm = (float)progress / cycle;
        float sNorm = this.stages.get(stageIdx).getInstantNormalized();
        if (nextNorm <= sNorm) {
            nextNorm += 1f;
        }
        if (curNorm < sNorm) {
            curNorm += 1f;
        }
        return (int)Math.max(0, (nextNorm - curNorm) * cycle);
    }

    public @NotNull LampSignal getActiveSignal(
        long effectiveTime, @NotNull BlockPos lightPos, int unitIndex
    ) {
        int stageIdx = this.getCurrentStageIndex(effectiveTime);
        if (stageIdx < 0) {
            return LampSignal.OFF;
        }
        LightConfig config = this.lights.get(lightPos);
        int count = config != null ? config.getUnitCount() : 3;
        return this.stages.get(stageIdx).getSignal(lightPos, unitIndex, count);
    }

    public @Nullable LampSignal
    getActiveCountdownColor(long effectiveTime, @NotNull BlockPos lightPos) {
        int stageIdx = this.getCurrentStageIndex(effectiveTime);
        if (stageIdx < 0) {
            return null;
        }
        LightConfig config = this.lights.get(lightPos);
        int count = config != null ? config.getUnitCount() : 3;
        StageState stage = this.stages.get(stageIdx);
        for (int i = 0; i < count; i++) {
            LampSignal sig = stage.getSignal(lightPos, i, count);
            if (sig == LampSignal.RED) {
                return this.redCountdownYellow ? LampSignal.YELLOW :
                       LampSignal.RED;
            }
            if (sig == LampSignal.GREEN || sig == LampSignal.GREEN_FLASHING) {
                return LampSignal.GREEN;
            } else if (sig == LampSignal.YELLOW ||
                       sig == LampSignal.YELLOW_FLASHING) {
                return LampSignal.YELLOW;
            }
        }
        return null;
    }

    public int getRemainingSecondsForCountdown(
        long effectiveTime, @NotNull BlockPos lightPos, boolean isExternalTimer
    ) {
        int stageIdx = this.getCurrentStageIndex(effectiveTime);
        if (stageIdx < 0 || this.stages.isEmpty()) {
            return -1;
        }
        LightConfig config = this.lights.get(lightPos);
        int count = config != null ? config.getUnitCount() : 3;
        StageState curStage = this.stages.get(stageIdx);

        LampSignal activeSig = LampSignal.OFF;
        for (int i = 0; i < count; i++) {
            LampSignal s = curStage.getSignal(lightPos, i, count);
            if (s.isLit()) {
                activeSig = s;
                break;
            }
        }
        if (!activeSig.isLit()) {
            return -1;
        }

        int threshold;
        if (activeSig == LampSignal.RED) {
            threshold = this.redCountdownThreshold;
        } else if (activeSig == LampSignal.GREEN ||
                   activeSig == LampSignal.GREEN_FLASHING) {
            threshold = this.greenCountdownThreshold;
        } else if (activeSig == LampSignal.YELLOW ||
                   activeSig == LampSignal.YELLOW_FLASHING) {
            if (!isExternalTimer) {
                return -1;
            }
            threshold = this.yellowCountdownThreshold;
        } else {
            return -1;
        }

        if (threshold <= 0) {
            return -1;
        }

        int remTicks = this.getRemainingTicksInStage(effectiveTime, stageIdx);
        int cycle = this.calculateTotalCycle();
        int size = this.stages.size();
        int nextStage = (stageIdx + 1) % size;
        int visited = 0;
        while (visited < size - 1) {
            StageState ns = this.stages.get(nextStage);
            LampSignal nextSig = LampSignal.OFF;
            for (int i = 0; i < count; i++) {
                LampSignal s = ns.getSignal(lightPos, i, count);
                if (s.isLit()) {
                    nextSig = s;
                    break;
                }
            }
            boolean sameColor = isSameColor(activeSig, nextSig);
            if (!sameColor) {
                break;
            }
            if (this.timingMode == TimingMode.TIME_INTERVAL) {
                remTicks += ns.getDurationTicks();
            } else {
                float sNorm = ns.getInstantNormalized();
                float nextNorm =
                this.stages.get((nextStage + 1) % size).getInstantNormalized();
                if (nextNorm <= sNorm) {
                    nextNorm += 1f;
                }
                remTicks += (int)Math.max(0, (nextNorm - sNorm) * cycle);
            }
            nextStage = (nextStage + 1) % size;
            visited++;
        }

        int remSeconds = (remTicks + 19) / 20;
        if (remSeconds > threshold) {
            return -1;
        }
        return remSeconds < 100 ? remSeconds :
               ((isExternalTimer && threshold > 99) ?
                (this.extendedSeconds ? Math.min(remSeconds, 159) : 99) : -1);
    }

    public void addLight(@NotNull BlockPos pos, @NotNull LightConfig config) {
        this.lights.put(pos, config);
        for (StageState s : this.stages) {
            if (!s.containsLight(pos)) {
                s.setSignal(pos, 0, LampSignal.RED, config.getUnitCount());
            }
        }
    }

    public void removeLight(@NotNull BlockPos pos) {
        this.lights.remove(pos);
        for (StageState s : this.stages) {
            s.removePos(pos);
        }
        this.countdownBindings.values().removeIf(pos::equals);
    }

    public void
    bindCountdown(@NotNull BlockPos timerPos, @NotNull BlockPos lightPos) {
        this.countdownBindings.put(timerPos, lightPos);
    }

    public void removeCountdown(@NotNull BlockPos timerPos) {
        this.countdownBindings.remove(timerPos);
    }

    public void removePos(@NotNull BlockPos pos) {
        if (this.lights.containsKey(pos)) {
            this.removeLight(pos);
        }
        if (this.countdownBindings.containsKey(pos)) {
            this.removeCountdown(pos);
        }
    }

    private void write(ByteBuf buf) {
        Uuids.PACKET_CODEC.encode(buf, this.id);
        PacketCodecs.STRING.encode(buf, this.name);
        TimingMode.PACKET_CODEC.encode(buf, this.timingMode);
        PacketCodecs.VAR_INT.encode(buf, this.totalCycleTicks);
        PacketCodecs.BOOLEAN.encode(buf, this.syncWithDayNight);
        PacketCodecs.VAR_INT.encode(buf, this.redCountdownThreshold);
        PacketCodecs.VAR_INT.encode(buf, this.greenCountdownThreshold);
        PacketCodecs.VAR_INT.encode(buf, this.yellowCountdownThreshold);
        PacketCodecs.BOOLEAN.encode(buf, this.redCountdownYellow);
        PacketCodecs.BOOLEAN.encode(buf, this.extendedSeconds);

        buf.writeInt(this.stages.size());
        for (StageState s : this.stages) {
            StageState.PACKET_CODEC.encode(buf, s);
        }

        buf.writeInt(this.lights.size());
        for (Map.Entry<BlockPos, LightConfig> e : this.lights.entrySet()) {
            BlockPos.PACKET_CODEC.encode(buf, e.getKey());
            LightConfig.PACKET_CODEC.encode(buf, e.getValue());
        }

        buf.writeInt(this.countdownBindings.size());
        for (Map.Entry<BlockPos, BlockPos> e :
             this.countdownBindings.entrySet()) {
            BlockPos.PACKET_CODEC.encode(buf, e.getKey());
            BlockPos.PACKET_CODEC.encode(buf, e.getValue());
        }
    }

    @Override
    @Contract(value = "null -> false", pure = true)
    public boolean equals(Object o) {
        return this == o || (
            o instanceof TrafficLightGroup that &&
            Objects.equals(this.id, that.id)
        );
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }
}
