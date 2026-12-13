package io.github.eat_ram.cntrafficsymbols.core.helper;

import io.github.eat_ram.cntrafficsymbols.core.struct.HorPosition9;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

public abstract class HorPosition9Mirrorer {
    @Contract(pure = true)
    public static @NotNull HorPosition9 mirrorX(@NotNull HorPosition9 v) {
        return v.id == 0 ? v : HorPosition9.byID(((9 - v.id) & 7) + 1);
    }

    @Contract(pure = true)
    public static @NotNull HorPosition9 mirrorZ(@NotNull HorPosition9 v) {
        return v.id == 0 ? v : HorPosition9.byID(((13 - v.id) & 7) + 1);
    }

    @Contract(value = "-> fail", pure = true)
    private HorPosition9Mirrorer() {
        throw new UnsupportedOperationException("Utility class");
    }
}
