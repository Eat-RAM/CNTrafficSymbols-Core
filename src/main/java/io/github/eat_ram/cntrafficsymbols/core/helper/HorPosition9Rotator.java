package io.github.eat_ram.cntrafficsymbols.core.helper;

import io.github.eat_ram.cntrafficsymbols.core.struct.HorPosition9;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

public abstract class HorPosition9Rotator {
    @Contract(pure = true)
    public static @NotNull HorPosition9
    rotate(@NotNull HorPosition9 v, int t) {
        return v.id == 0 ? v :
               HorPosition9.byID(((v.id - 1 + (t * 2)) & 7) + 1);
    }

    @Contract(value = "-> fail", pure = true)
    private HorPosition9Rotator() {
        throw new UnsupportedOperationException("Utility class");
    }
}
