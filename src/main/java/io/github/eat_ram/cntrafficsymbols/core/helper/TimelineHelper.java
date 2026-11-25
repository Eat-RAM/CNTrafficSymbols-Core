package io.github.eat_ram.cntrafficsymbols.core.helper;

import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.world.World;
import net.minecraft.world.attribute.timeline.Timeline;
import net.minecraft.world.attribute.timeline.Timelines;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public abstract class TimelineHelper {
    public static @Nullable Timeline getDayTimeline(@NotNull World world) {
        for (RegistryEntry<Timeline> i : world.getDimension().timelines()) {
            if (i.matchesKey(Timelines.DAY)) {
                return i.value();
            }
        }
        return world.getRegistryManager().getOptionalEntry(Timelines.DAY)
               .map(RegistryEntry::value).orElse(null);
    }

    public static int getDayPeriod(@NotNull World world) {
        Timeline tl = getDayTimeline(world);
        if (tl == null) {
            return 24000;
        }
        java.util.Optional<Integer> opt = tl.getPeriod();
        return opt.isPresent() ? opt.get().intValue() : 24000;
    }

    public static long getEffectiveDayTime(@NotNull World world) {
        Timeline tl = getDayTimeline(world);
        return tl == null ? world.getDimensionTime() :
               tl.getEffectiveTimeOfDay(world.getClocks());
    }

    public static double getDaytimeProgress(@NotNull World world) {
        int period = getDayPeriod(world);
        long time = getEffectiveDayTime(world);
        return (double)((time % period + period) % period) / period;
    }

    public static long
    getEffectiveTime(@NotNull World world, boolean syncWithDayNight) {
        return syncWithDayNight ? Math.floorMod(
            getEffectiveDayTime(world), getDayPeriod(world)
        ) : world.getTime();
    }

    @Contract(value = "-> fail", pure = true)
    private TimelineHelper() {
        throw new UnsupportedOperationException("Utility class");
    }
}
