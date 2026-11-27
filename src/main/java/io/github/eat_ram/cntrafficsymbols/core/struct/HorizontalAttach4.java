package io.github.eat_ram.cntrafficsymbols.core.struct;

import net.minecraft.state.property.EnumProperty;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Range;

public enum HorizontalAttach4
implements net.minecraft.util.StringIdentifiable {
    DOWN("down", 0), MIDDLE("middle", 1), UP("up", 2), CEILING("ceiling", 3);

    public final @NotNull String str;
    public final @Range(from = 0, to = 3) int id;

    HorizontalAttach4(@NotNull String n, @Range(from = 0, to = 3) int i) {
        this.str = n;
        this.id = i;
    }

    @Override
    @Contract(pure = true)
    public @NotNull String asString() {
        return this.str;
    }

    private static final HorizontalAttach4[] VARS =
    {DOWN, MIDDLE, UP, CEILING};

    @Contract(pure = true)
    public static HorizontalAttach4 byID(int id) {
        return VARS[id];
    }

    public static final EnumProperty<HorizontalAttach4> ATTACHMENT =
    EnumProperty.of("attachment", HorizontalAttach4.class);
}
