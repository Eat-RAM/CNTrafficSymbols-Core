package io.github.eat_ram.cntrafficsymbols.core.helper;

import net.minecraft.world.World;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

public abstract class TimelineHelper {
    public static int getDayPeriod(@NotNull World world) {
        return 24000;
    }

    public static long getEffectiveDayTime(@NotNull World world) {
        return world.getTimeOfDay();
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
